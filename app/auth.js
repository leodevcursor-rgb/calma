(function () {
  var api = window.CalmaApi;
  var mode = "login";
  var booted = false;

  function $(id) {
    return document.getElementById(id);
  }

  function showErr(id, msg) {
    var el = $(id);
    if (!msg) {
      el.hidden = true;
      el.textContent = "";
      return;
    }
    el.hidden = false;
    el.textContent = msg;
  }

  function setMode(next) {
    mode = next;
    var reg = next === "register";
    $("authTabLogin").setAttribute("aria-selected", String(!reg));
    $("authTabReg").setAttribute("aria-selected", String(reg));
    $("authTitle").textContent = reg ? "Criar conta" : "Entrar";
    $("authLede").textContent = reg
      ? "A conta é do terapeuta. A senha precisa de pelo menos 8 caracteres."
      : "E-mail e senha do terapeuta.";
    $("authSubmit").textContent = reg ? "Criar conta" : "Entrar";
    $("authNameWrap").hidden = !reg;
    $("authPassHint").hidden = !reg;
    $("authPass").autocomplete = reg ? "new-password" : "current-password";
    showErr("authErr", "");
  }

  function showTerms() {
    $("authFormBox").hidden = true;
    $("termsBox").hidden = false;
  }

  function enterApp() {
    if (booted) return;
    booted = true;
    document.documentElement.classList.add("calma-in");
    if (typeof window.bootCalma === "function") window.bootCalma();
  }

  function afterAuth(res) {
    api.saveSession(res.token, res.user);
    return api.me().then(function (user) {
      api.saveSession(res.token, user);
      if (user && user.termsAccepted) return openDeck();
      return api.termsStatus().then(function (st) {
        if (st && st.accepted) return openDeck();
        showTerms();
      });
    });
  }

  function openDeck() {
    return api.getState().then(function (state) {
      var had = api.applyState(state);
      if (!had && Object.keys(api.snapshot()).length) return api.putState(api.snapshot());
    }).then(function () {
      enterApp();
    });
  }

  $("authTabLogin").addEventListener("click", function () { setMode("login"); });
  $("authTabReg").addEventListener("click", function () { setMode("register"); });

  $("authForm").addEventListener("submit", function (e) {
    e.preventDefault();
    showErr("authErr", "");
    var email = $("authEmail").value.trim();
    var password = $("authPass").value;
    var name = $("authName").value.trim();
    if (!email || !password) {
      showErr("authErr", "Informe e-mail e senha.");
      return;
    }
    if (mode === "register" && password.length < 8) {
      showErr("authErr", "A senha deve ter pelo menos 8 caracteres.");
      return;
    }
    $("authSubmit").disabled = true;
    var req = mode === "register" ? api.register(email, password, name) : api.login(email, password);
    req.then(afterAuth).catch(function (err) {
      showErr("authErr", err.message || "Não foi possível entrar.");
    }).then(function () {
      $("authSubmit").disabled = false;
    });
  });

  $("termsChk").addEventListener("change", function () {
    $("termsBtn").disabled = !$("termsChk").checked;
  });

  $("termsBtn").addEventListener("click", function () {
    showErr("termsErr", "");
    $("termsBtn").disabled = true;
    api.acceptTerms().then(function () {
      return openDeck();
    }).catch(function (err) {
      showErr("termsErr", err.message || "Não foi possível registrar o aceite.");
      $("termsBtn").disabled = false;
    });
  });

  $("btnSair").addEventListener("click", function () {
    api.flush().then(function () {
      api.clearSession();
      location.reload();
    });
  });

  if (api.loggedIn()) {
    api.me().then(function (user) {
      api.saveSession(api.token, user);
      if (user && user.termsAccepted) return openDeck();
      showTerms();
    }).catch(function () {
      api.clearSession();
    });
  }
})();
