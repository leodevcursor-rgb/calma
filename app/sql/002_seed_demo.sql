-- CALMA · seed demo
-- Intencionalmente NÃO insere usuário com hash bcrypt fixo (evita hash errado).
--
-- Usuário demo (dev): demo@asa.local / demo1234
--   * Criado automaticamente no boot da API (perfil "dev", calma.demo-user.enabled=true)
--     por DemoUserRunner, usando o mesmo BCrypt do AuthService.
--   * Alternativa: POST /api/v1/auth/register { "email": "demo@asa.local", "password": "demo1234" }
--
-- Nada a executar neste script.
SELECT 1;
