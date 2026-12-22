-- Chaves de e-mail/telefone passam a exigir o dado do próprio cadastro: remove as que não batem.
DELETE FROM pix_keys
 WHERE tipo = 'EMAIL'
   AND NOT EXISTS (SELECT 1 FROM usuarios u WHERE u.id = pix_keys.usuario_id AND u.email = pix_keys.chave);

DELETE FROM pix_keys
 WHERE tipo = 'TELEFONE'
   AND NOT EXISTS (
       SELECT 1 FROM usuarios u
        WHERE u.id = pix_keys.usuario_id
          AND pix_keys.chave IN (
              REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(u.telefone, '(', ''), ')', ''), ' ', ''), '-', ''), '.', ''),
              '55' || REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(u.telefone, '(', ''), ')', ''), ' ', ''), '-', ''), '.', ''),
              '+55' || REPLACE(REPLACE(REPLACE(REPLACE(REPLACE(u.telefone, '(', ''), ')', ''), ' ', ''), '-', ''), '.', '')));
