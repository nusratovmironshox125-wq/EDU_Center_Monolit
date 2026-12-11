-- One database: rows of different modules can reference each other with real foreign keys.
-- Users are never deleted (only deactivated), so these keys never block normal work.

ALTER TABLE groups ADD CONSTRAINT fk_groups_teacher FOREIGN KEY (teacher_id) REFERENCES users (id);
ALTER TABLE enrollments ADD CONSTRAINT fk_enrollments_student FOREIGN KEY (student_id) REFERENCES users (id);
ALTER TABLE attendances ADD CONSTRAINT fk_attendances_student FOREIGN KEY (student_id) REFERENCES users (id);

ALTER TABLE assignments ADD CONSTRAINT fk_assignments_group FOREIGN KEY (group_id) REFERENCES groups (id);
ALTER TABLE submissions ADD CONSTRAINT fk_submissions_student FOREIGN KEY (student_id) REFERENCES users (id);
ALTER TABLE quiz_attempts ADD CONSTRAINT fk_quiz_attempts_student FOREIGN KEY (student_id) REFERENCES users (id);
ALTER TABLE grades ADD CONSTRAINT fk_grades_student FOREIGN KEY (student_id) REFERENCES users (id);
ALTER TABLE grades ADD CONSTRAINT fk_grades_group FOREIGN KEY (group_id) REFERENCES groups (id);

ALTER TABLE materials ADD CONSTRAINT fk_materials_group FOREIGN KEY (group_id) REFERENCES groups (id);
ALTER TABLE videos ADD CONSTRAINT fk_videos_group FOREIGN KEY (group_id) REFERENCES groups (id);
ALTER TABLE video_progress ADD CONSTRAINT fk_video_progress_student FOREIGN KEY (student_id) REFERENCES users (id);

ALTER TABLE tariffs ADD CONSTRAINT fk_tariffs_group FOREIGN KEY (group_id) REFERENCES groups (id);
ALTER TABLE discounts ADD CONSTRAINT fk_discounts_student FOREIGN KEY (student_id) REFERENCES users (id);
ALTER TABLE charges ADD CONSTRAINT fk_charges_enrollment FOREIGN KEY (enrollment_id) REFERENCES enrollments (id);
ALTER TABLE charges ADD CONSTRAINT fk_charges_student FOREIGN KEY (student_id) REFERENCES users (id);
ALTER TABLE charges ADD CONSTRAINT fk_charges_group FOREIGN KEY (group_id) REFERENCES groups (id);
ALTER TABLE payments ADD CONSTRAINT fk_payments_student FOREIGN KEY (student_id) REFERENCES users (id);

ALTER TABLE notifications ADD CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id);
