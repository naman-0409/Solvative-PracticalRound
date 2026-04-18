insert into books (id, isbn, title, author, genre, total_copies, available_copies) values
('11111111-1111-1111-1111-111111111111', '978-1234567890', 'Clean Code', 'Robert C. Martin', 'Software', 5, 5),
('22222222-2222-2222-2222-222222222222', '978-0987654321', 'Domain-Driven Design', 'Eric Evans', 'Architecture', 2, 0),
('33333333-3333-3333-3333-333333333333', '978-1122334455', 'Effective Java', 'Joshua Bloch', 'Software', 4, 4);

insert into members (id, email, name, membership_status, joined_at) values
('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa', 'member@bookvault.local', 'Mia Member', 'ACTIVE', current_timestamp),
('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb', 'suspended@bookvault.local', 'Sam Suspended', 'SUSPENDED', current_timestamp);

insert into app_users (id, username, password, role, member_id) values
('99999999-9999-9999-9999-999999999999', 'librarian', '$2a$10$/1yUbio7rft7pmoNam4Q8Or2Ff/DTuVaILq2o/3uNd.P5fyV3BrcO', 'LIBRARIAN', null),
('88888888-8888-8888-8888-888888888888', 'member', '$2a$10$SQkm5Gl3OfAH8W1MODxVPumnBIg8XdWioTxbYPscshx2.G4E.ZwSi', 'MEMBER', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa');
