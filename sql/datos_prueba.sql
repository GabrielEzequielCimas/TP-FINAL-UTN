-- datos de prueba para desarrollo, correr despues de ESQUEMA.sql
--   mysql -u root -p sigab < sql/datos_prueba.sql
--
-- un usuario por rol, todos con clave Admin1234!, una carrera con sus materias, su plan y 3 estudiantes
-- no usar en el vps sin cambiar las claves
-- hash generado con PasswordUtil (ver README)

USE sigab;
SET NAMES utf8mb4;

INSERT INTO usuario (legajo, nombre, apellido, dni, email, nombre_usuario, password_hash, rol_id)
SELECT d.legajo, d.nombre, d.apellido, d.dni, d.email, d.nombre_usuario,
       '$2a$12$3lgMbI3cmfdJ7gZkVpJdUOT0mWCSEWEdW.6WaeIgIF.TfmsxgQ.Uy', r.rol_id
FROM (
  SELECT 'PRB-001' AS legajo, 'Admin' AS nombre, 'Prueba' AS apellido, '90000001' AS dni,
         'admin@sigab.local' AS email, 'admin' AS nombre_usuario, 'Administrador' AS rol
  UNION ALL SELECT 'PRB-002', 'Tesorería',    'Prueba', '90000002', 'tesoreria@sigab.local',   'tesoreria',   'Tesoreria'
  UNION ALL SELECT 'PRB-003', 'Académico',    'Prueba', '90000003', 'academico@sigab.local',   'academico',   'Academico'
  UNION ALL SELECT 'PRB-004', 'Comité Becas', 'Prueba', '90000004', 'comitebecas@sigab.local', 'comitebecas', 'Comite Becas'
  UNION ALL SELECT 'PRB-005', 'Auditor',      'Prueba', '90000005', 'auditor@sigab.local',     'auditor',     'Auditor'
) d
JOIN rol r ON r.nombre = d.rol;



INSERT INTO carrera (codigo, nombre, duracion_anios) VALUES
  ('TUP', 'Tecnicatura Universitaria en Programación', 2);

INSERT INTO materia (codigo, nombre) VALUES
  -- 1er año
  ('ASO',   'Arquitectura y Sistemas Operativos'),
  ('BD1',   'Base de Datos I'),
  ('ING1',  'Inglés I'),
  ('MAT',   'Matemática'),
  ('OE',    'Organización Empresarial'),
  ('PYE',   'Probabilidad y Estadística'),
  ('PROG1', 'Programación I'),
  ('PROG2', 'Programación II'),
  -- 2do año
  ('BD2',   'Base de Datos II'),
  ('GDS',   'Gestión de Desarrollo de Software'),
  ('ING2',  'Inglés II'),
  ('IAD',   'Introducción al Análisis de Datos'),
  ('LEG',   'Legislación'),
  ('MS1',   'Metodología de Sistemas I'),
  ('MS2',   'Metodología de Sistemas II'),
  ('PROG3', 'Programación III'),
  ('PROG4', 'Programación IV'),
  ('TFI',   'Trabajo Final Integrador');

-- plan de la TUP con las materias en su año
-- INSERT IGNORE para poder correr este bloque solo en una base que ya tiene lo anterior
INSERT IGNORE INTO plan_estudio (codigo, nombre, carrera_id, anio_vigencia)
SELECT 'TUP-2024', 'Plan 2024', carrera_id, 2024 FROM carrera WHERE codigo = 'TUP';

INSERT IGNORE INTO plan_estudio_materia (plan_estudio_id, materia_id, anio_nivel)
SELECT p.plan_estudio_id, m.materia_id,
       CASE WHEN m.codigo IN ('ASO','BD1','ING1','MAT','OE','PYE','PROG1','PROG2') THEN 1 ELSE 2 END
FROM plan_estudio p
JOIN materia m ON m.codigo IN ('ASO','BD1','ING1','MAT','OE','PYE','PROG1','PROG2',
                               'BD2','GDS','ING2','IAD','LEG','MS1','MS2','PROG3','PROG4','TFI')
WHERE p.codigo = 'TUP-2024';

-- estudiantes de ejemplo en el plan TUP-2024, mismo formato de legajo que genera la app
INSERT IGNORE INTO estudiante (legajo, nombre, apellido, dni, email, telefono, plan_estudio_id)
SELECT d.legajo, d.nombre, d.apellido, d.dni, d.email, d.telefono, p.plan_estudio_id
FROM (
  SELECT '2026-0001' AS legajo, 'Lucía' AS nombre, 'Fernández' AS apellido, '41000001' AS dni,
         'lucia.fernandez@mail.com' AS email, '11 5555-0001' AS telefono
  UNION ALL SELECT '2026-0002', 'Martín', 'Gómez',  '41000002', 'martin.gomez@mail.com',  '11 5555-0002'
  UNION ALL SELECT '2026-0003', 'Sofía',  'López',  '41000003', 'sofia.lopez@mail.com',   '11 5555-0003'
) d
JOIN plan_estudio p ON p.codigo = 'TUP-2024';
