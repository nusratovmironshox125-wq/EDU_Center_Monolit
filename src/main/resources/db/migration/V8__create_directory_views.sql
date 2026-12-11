-- Read models for the other modules (learning, media, billing, insight, notification).
-- One database, so a VIEW over the academic tables is enough; no copies of the data are kept.

-- A group with its course and grading scheme.
CREATE VIEW group_refs AS
SELECT g.id,
       g.course_id,
       c.name                                AS course_name,
       g.teacher_id,
       g.name,
       g.status,
       s.code                                AS scheme_code,
       s.config                              AS scheme_config,
       c.weights,
       c.monthly_price,
       GREATEST(g.updated_at, c.updated_at)  AS updated_at
FROM groups g
         JOIN courses c ON c.id = g.course_id
         JOIN grading_schemes s ON s.id = c.grading_scheme_id;

-- A student in a group (enrollment) with the course price.
CREATE VIEW group_students AS
SELECT e.group_id,
       e.student_id,
       e.id            AS enrollment_id,
       e.status,
       e.joined_at,
       e.left_at,
       c.monthly_price,
       e.updated_at
FROM enrollments e
         JOIN groups g ON g.id = e.group_id
         JOIN courses c ON c.id = g.course_id;
