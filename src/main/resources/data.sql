-- Initial data for Student Tracker Application

-- Insert data for table `roles`
INSERT INTO `roles` VALUES (1,'ADMIN'),(2,'TEACHER'),(3,'STUDENT');

-- Insert data for table `users`
INSERT INTO `users` VALUES 
(1,'admin','$2a$10$9.k9kM/AY9vxwQiYIyS62OdrKV6o5a3kIfLoz8Zs.uuVKxr7U/d4O',1),
(6,'admin1','$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6',1),
(7,'teacher','$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6',2),
(8,'student','$2a$10$slYQmyNdGzTn7ZLBXBChFOC9f6kFjAqPhccnP6DxlWXx2lPk1C3G6',3),
(9,'admin@example.com','$2a$10$xn3LI/AjqicFYZFruSwve.681477XaVNaUQbr1gioaWPn4t1KsnmG',1),
(10,'teacher@example.com','$2a$10$IqTJTjn39IU5.7sSCDQxzu3xug6z/LPU6IF0azE/8CkHCwYEnwBX.',2),
(11,'teacher123','$2a$10$IqTJTjn39IU5.7sSCDQxzu3xug6z/LPU6IF0azE/8CkHCwYEnwBX.',2),
(13,'teacher1234','$2a$10$IqTJTjn39IU5.7sSCDQxzu3xug6z/LPU6IF0azE/8CkHCwYEnwBX.',2),
(14,'student1234','$2a$10$E2UPv7arXmp3q0LzVzCBNeb4B4AtbTAGjkefVDnSztOwE7Gix6kea',3),
(16,'john@luv2code.com','$2a$10$E2UPv7arXmp3q0LzVzCBNeb4B4AtbTAGjkefVDnSztOwE7Gix6kea',3),
(17,'admin112','$2a$10$rby1pA8qpEcRYtgni2fz9.ElkXll.qOPPdfoWmvQm4CCM81owx6Ee',1);

-- Insert data for table `teachers`
INSERT INTO `teachers` VALUES 
(1,'Alice Johnson','alice.johnson@example.com','123-456-7890'),
(2,'Bob Smith','bob.smith@example.com','234-567-8901'),
(3,'Catherine Brown','catherine.brown@example.com','345-678-9012'),
(4,'David Wilson','david.wilson@example.com','456-789-0123'),
(6,'mohammad','moh87@gmail.com','079590935'),
(7,'mohammad12','y44@gmail,com','0795950965'),
(8,'Omar','Omar@gmail.com','0795950980'),
(9,'yyy','yyy@gmail.com','0795950910'),
(10,'bilal','bilal@gmail.com','0795958274'),
(11,'bilal22','bilal223@gmail.com','0795985214'),
(12,'bilal234','bilal234@gmail.com','0795953301');

-- Insert data for table `student`
INSERT INTO `student` VALUES 
(2,'John','Doe','john@luv2code.com'),
(3,'Ajay','Rao','ajay@luv2code.com'),
(4,'Bill','Neely','bill@luv2code.com'),
(5,'Maxwell','Dixon','max@luv2code.com'),
(6,'Mary','Public','mary@luv2code.com'),
(7,'John','Doe','john@luv2code.com'),
(8,'Hadi','Rao','Rao@luv2code.com');

-- Insert data for table `courses`
INSERT INTO `courses` VALUES 
(1,'Mathematics 102','Mathematics 102 An introductory course to basic mathematics concepts.',3),
(2,'Physics 101','Fundamentals of physics including motion, forces, and energy.',2),
(3,'Chemistry 101','Basic principles of chemistry including atoms, molecules, and reactions.',3),
(4,'Biology 101','Introduction to biological sciences covering cells, genetics, and evolution.',4),
(6,'Computer Science 101','Introduction to computer science and programming fundamentals.',7),
(7,'English Literature','Study of major works of English literature from various periods.',1),
(13,'English Literatur','Test Description',4);

-- Insert data for table `student_course`
INSERT INTO `student_course` VALUES (2,3),(2,4);

-- Insert data for table `advertisements`
INSERT INTO `advertisements` VALUES 
(1,'New Course Available','Enroll in our new Mathematics course starting next month!','2024-09-30'),
(3,'New Course Available 2022','Enroll in our new Mathematics course starting next month!','2024-09-30'),
(4,'Guest Lecture Series','Join us for a series of guest lectures by industry experts.','2024-09-30'),
(5,'Career Fair','Participate in our annual career fair to meet potential employers.','2024-09-30'),
(6,'Workshop on AI','Attend our workshop on Artificial Intelligence and Machine Learning.','2024-09-30'),
(7,'Workshop on Data science','Data science is the study of data to extract meaningful insights for business','2024-10-01');

-- Insert data for table `contact`
INSERT INTO `contact` VALUES 
(1,'yazan','yazan@gmail.com','This is a test message!!'),
(2,'John Doe','johndoe@example.com','This is a sample message.'),
(3,'mohammad','mohammad@gmail.com','Hi'),
(4,'omar','omar@gmail.com','omar!!!!');
