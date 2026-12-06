-- CALMA · conta padrão (mesmo login das outras trilhas)
-- E-mail: priscila@asa.test
-- Senha:  senha12345
-- Idempotente: volume novo (init) e banco já existente (deploy).

INSERT INTO users (id, email, password_hash, name, role, created_at, updated_at)
VALUES (
  'a1111111-1111-1111-1111-111111111111',
  'priscila@asa.test',
  '$2a$10$Xhc/pfmlNyM7qn0awZmNm.Cl4X3J9OXJ/Zqm/7DWYr5yen38HdxNq',
  'Priscila Demo',
  'therapist',
  now(),
  now()
)
ON CONFLICT (email) DO NOTHING;

INSERT INTO terms_acceptances (id, user_id, terms_version, accepted_at)
SELECT gen_random_uuid(), 'a1111111-1111-1111-1111-111111111111', '2026-10', now()
WHERE NOT EXISTS (
  SELECT 1 FROM terms_acceptances
  WHERE user_id = 'a1111111-1111-1111-1111-111111111111'
    AND terms_version = '2026-10'
);
