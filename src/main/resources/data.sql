INSERT INTO users (name, grade, class_name, number, role) VALUES
                                                              ('전수안', 2, 4, 6, 'STUDENT'),
                                                              ('전승호', 2, 4, 12, 'STUDENT'),
                                                              ('이도연', 2, 4, 5, 'STUDENT'),
                                                              ('김학생', 2, 4, 14, 'STUDENT'),
                                                              ('박학생', 2, 4, 15, 'STUDENT'),
                                                              ('이도형', 0, 0, 0, 'TEACHER');

INSERT INTO rooms (name, in_use) VALUES
                                     ('프로젝트 3실', FALSE),
                                     ('랩 8실', TRUE),
                                     ('랩 13실', FALSE);

INSERT INTO shifts (user_id, room_id, reason, check_point, status, created_at, updated_at) VALUES
                                                                                               (1, 1, '나르샤 프로젝트 회의', 'AFTERNOON', 'PENDING', TIMESTAMP '2026-11-20 09:00:00', TIMESTAMP '2026-11-20 09:00:00'),
                                                                                               (2, 2, '대회 발표 준비', 'NIGHTTIME', 'APPROVED', TIMESTAMP '2026-11-20 09:10:00', TIMESTAMP '2026-11-20 09:30:00'),
                                                                                               (3, 3, '동아리 프로젝트 회의', 'LASTTIME', 'REJECTED', TIMESTAMP '2026-11-20 09:20:00', TIMESTAMP '2026-11-20 09:40:00'),
                                                                                               (1, 3, '자율 동아리 활동', 'AFTERNOON', 'PENDING', TIMESTAMP '2026-11-19 16:00:00', TIMESTAMP '2026-11-19 16:00:00');

INSERT INTO shift_participants (shift_id, user_id) VALUES
                                                       (1, 1), (1, 4),
                                                       (2, 2), (2, 5),
                                                       (3, 3),
                                                       (4, 1);

INSERT INTO approvals (shift_id, approver_id, created_at, updated_at) VALUES
    (2, 6, TIMESTAMP '2026-11-20 09:30:00', TIMESTAMP '2026-11-20 09:30:00');