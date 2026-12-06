/* CALMA · cliente da API Spring Boot (/api/v1) */
(function (global) {
  var LS_TOKEN = "calma-api-token";
  var LS_USER = "calma-api-user";
  var KEYS = ["favs", "favNotes", "hist", "prefs", "reg"];
  var syncT = null;

  function originBase() {
    var proto = location.protocol;
    if (proto === "http:" || proto === "https:") return location.origin;
    return "http://localhost:8080";
  }

  var Api = {
    base: originBase(),
    token: null,
    user: null,

    load: function () {
      try {
        this.token = localStorage.getItem(LS_TOKEN);
        this.user = JSON.parse(localStorage.getItem(LS_USER) || "null");
      } catch (e) {
        this.token = null;
        this.user = null;
      }
    },

    consumeSso: function () {
      try {
        var params = new URLSearchParams(location.search);
        var sso = params.get("sso");
        if (!sso) return;
        this.saveSession(sso, this.user);
        params.delete("sso");
        var q = params.toString();
        history.replaceState(null, "", location.pathname + (q ? "?" + q : "") + location.hash);
      } catch (e) {}
    },

    saveSession: function (token, user) {
      this.token = token;
      this.user = user || null;
      try {
        localStorage.setItem(LS_TOKEN, token);
        localStorage.setItem(LS_USER, JSON.stringify(this.user));
      } catch (e) {}
    },

    clearSession: function () {
      this.token = null;
      this.user = null;
      try {
        localStorage.removeItem(LS_TOKEN);
        localStorage.removeItem(LS_USER);
      } catch (e) {}
    },

    loggedIn: function () {
      return !!this.token;
    },

    request: function (method, path, body, opts) {
      var self = this;
      var headers = { Accept: "application/json" };
      if (body !== undefined) headers["Content-Type"] = "application/json";
      if (this.token) headers.Authorization = "Bearer " + this.token;
      return fetch(this.base + path, {
        method: method,
        headers: headers,
        body: body !== undefined ? JSON.stringify(body) : undefined,
        keepalive: !!(opts && opts.keepalive),
      })
        .then(function (res) {
          if (res.status === 204) return null;
          return res.text().then(function (text) {
            var data = null;
            try {
              data = text ? JSON.parse(text) : null;
            } catch (e) {
              data = { error: text };
            }
            if (!res.ok) {
              var msg = (data && (data.error || data.message)) || "Erro " + res.status;
              if (res.status === 401 && self.token) self.clearSession();
              var err = new Error(msg);
              err.status = res.status;
              throw err;
            }
            return data;
          });
        })
        .catch(function (e) {
          if (e && e.status) throw e;
          var err = new Error("Não consegui falar com o servidor. Confira sua conexão e tente de novo.");
          err.code = "network";
          throw err;
        });
    },

    register: function (email, password, name) {
      return this.request("POST", "/api/v1/auth/register", { email: email, password: password, name: name });
    },
    login: function (email, password) {
      return this.request("POST", "/api/v1/auth/login", { email: email, password: password });
    },
    me: function () {
      return this.request("GET", "/api/v1/me");
    },
    termsStatus: function () {
      return this.request("GET", "/api/v1/terms");
    },
    acceptTerms: function () {
      return this.request("POST", "/api/v1/terms/accept", {});
    },
    getState: function () {
      return this.request("GET", "/api/v1/me/state");
    },
    putState: function (state, opts) {
      return this.request("PUT", "/api/v1/me/state", state, opts);
    },

    snapshot: function () {
      var out = {};
      KEYS.forEach(function (k) {
        try {
          var v = localStorage.getItem("calma:" + k);
          if (v) out[k] = JSON.parse(v);
        } catch (e) {}
      });
      return out;
    },

    applyState: function (state) {
      if (!state || typeof state !== "object" || Array.isArray(state)) return false;
      var keys = Object.keys(state);
      if (!keys.length) return false;
      KEYS.forEach(function (k) {
        if (state[k] === undefined) return;
        try {
          localStorage.setItem("calma:" + k, JSON.stringify(state[k]));
        } catch (e) {}
      });
      return true;
    },

    scheduleSync: function () {
      var self = this;
      if (!this.token) return;
      clearTimeout(syncT);
      syncT = setTimeout(function () {
        self.putState(self.snapshot()).catch(function () {});
      }, 400);
    },

    flush: function () {
      if (!this.token) return Promise.resolve();
      clearTimeout(syncT);
      return this.putState(this.snapshot(), { keepalive: true }).catch(function () {});
    },
  };

  Api.load();
  Api.consumeSso();
  global.CalmaApi = Api;
  window.addEventListener("pagehide", function () {
    Api.flush();
  });
})(window);
