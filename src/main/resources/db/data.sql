-- 初始化测试数据
USE campus_running;

-- 插入默认管理员 (密码会在应用启动时自动更新为admin123)
INSERT INTO admins (username, password, nickname) VALUES 
('admin', '$2a$10$placeholder', '系统管理员')
ON DUPLICATE KEY UPDATE nickname = '系统管理员';

-- 插入学院
INSERT INTO colleges (name, code, description) VALUES 
('计算机科学与技术学院', 'CS', '培养计算机专业人才'),
('电子信息工程学院', 'EE', '培养电子信息专业人才'),
('机械工程学院', 'ME', '培养机械工程专业人才'),
('经济管理学院', 'EM', '培养经济管理专业人才'),
('外国语学院', 'FL', '培养外语专业人才');

-- 插入专业
INSERT INTO majors (name, code, college_id, description) VALUES 
('计算机科学与技术', 'CS001', 1, '计算机核心专业'),
('软件工程', 'CS002', 1, '软件开发专业'),
('人工智能', 'CS003', 1, 'AI方向'),
('电子信息工程', 'EE001', 2, '电子信息核心专业'),
('通信工程', 'EE002', 2, '通信方向'),
('机械设计制造', 'ME001', 3, '机械核心专业'),
('工商管理', 'EM001', 4, '管理核心专业'),
('英语', 'FL001', 5, '英语专业');

-- 插入学期
INSERT INTO semesters (name, start_date, end_date, is_current) VALUES 
('2024-2025学年第一学期', '2024-09-01', '2025-01-15', 0),
('2024-2025学年第二学期', '2025-02-17', '2025-07-10', 1);

-- 插入跑步任务
INSERT INTO running_tasks (semester_id, name, min_distance, max_distance, min_pace, max_pace, required_times, start_time, end_time, description) VALUES 
(2, '晨跑任务', 2.0, 5.0, 4.0, 9.0, 30, '06:00:00', '08:00:00', '每天早晨完成2-5公里跑步'),
(2, '课外锻炼', 1.5, 10.0, 3.0, 10.0, 20, '06:00:00', '22:00:00', '课余时间自由跑步');

-- 插入打卡点
INSERT INTO checkpoints (name, latitude, longitude, radius, description) VALUES 
('田径场入口', 30.123456, 120.123456, 50, '主田径场入口处'),
('图书馆前', 30.124567, 120.124567, 50, '图书馆正门'),
('食堂广场', 30.125678, 120.125678, 50, '一食堂门口'),
('体育馆', 30.126789, 120.126789, 50, '体育馆正门'),
('教学楼A', 30.127890, 120.127890, 50, 'A教学楼');

-- 插入跑步路线
INSERT INTO running_routes (name, distance, checkpoint_ids, description) VALUES 
('环校路线A', 2.5, '1,2,3,4,1', '经过图书馆、食堂的环校路线'),
('田径场路线', 2.0, '1,1', '田径场5圈'),
('晨跑路线', 3.0, '1,2,3,4,5,1', '完整环校晨跑路线');

-- 插入测试学生
INSERT INTO users (student_id, username, password, nickname, gender, phone, college_id, major_id, grade, class_name, weight, height, status) VALUES 
('2021001001', 'zhangsan', '$2a$10$placeholder', '张三', '男', '13800138001', 1, 1, '2021', '计科2101', 70.5, 175.0, 1),
('2021001002', 'lisi', '$2a$10$placeholder', '李四', '女', '13800138002', 1, 2, '2021', '软工2101', 55.0, 165.0, 1),
('2021002001', 'wangwu', '$2a$10$placeholder', '王五', '男', '13800138003', 2, 4, '2021', '电信2101', 68.0, 172.0, 1),
('2022001001', 'zhaoliu', '$2a$10$placeholder', '赵六', '女', '13800138004', 1, 1, '2022', '计科2201', 52.0, 160.0, 1),
('2022001002', 'sunqi', '$2a$10$placeholder', '孙七', '男', '13800138005', 1, 3, '2022', 'AI2201', 75.0, 180.0, 1);

-- 插入跑步记录
INSERT INTO running_records (user_id, semester_id, task_id, date, distance, duration, steps, calories, pace, avg_speed, is_valid) VALUES 
(1, 2, 1, '2025-03-10 07:00:00', 3.2, 1200, 4500, 200, 6.25, 9.6, 1),
(1, 2, 1, '2025-03-12 06:45:00', 2.8, 1050, 3900, 175, 6.25, 9.6, 1),
(1, 2, 2, '2025-03-13 18:00:00', 5.0, 1800, 7000, 320, 6.0, 10.0, 1),
(2, 2, 1, '2025-03-11 07:15:00', 2.5, 1000, 3500, 150, 6.67, 9.0, 1),
(2, 2, 1, '2025-03-13 06:50:00', 3.0, 1150, 4200, 180, 6.39, 9.4, 1),
(3, 2, 2, '2025-03-12 17:30:00', 4.0, 1500, 5600, 250, 6.25, 9.6, 1),
(4, 2, 1, '2025-03-10 07:20:00', 2.2, 900, 3100, 130, 6.82, 8.8, 1),
(5, 2, 1, '2025-03-11 06:55:00', 3.5, 1250, 4900, 220, 5.95, 10.1, 1);

-- 插入学生达标统计
INSERT INTO student_achievements (user_id, semester_id, task_id, completed_times, total_distance, total_duration, is_passed, score) VALUES 
(1, 2, 1, 2, 6.0, 2250, 0, NULL),
(1, 2, 2, 1, 5.0, 1800, 0, NULL),
(2, 2, 1, 2, 5.5, 2150, 0, NULL),
(3, 2, 2, 1, 4.0, 1500, 0, NULL),
(4, 2, 1, 1, 2.2, 900, 0, NULL),
(5, 2, 1, 1, 3.5, 1250, 0, NULL);

-- 插入公告
INSERT INTO announcements (title, content, type, is_top, is_published, publish_time, created_by) VALUES 
('关于2025年春季学期跑步任务的通知', '各位同学：\n\n本学期跑步任务已开始，请按时完成晨跑和课外锻炼任务。\n\n晨跑要求：每天6:00-8:00，完成2-5公里\n课外锻炼：每天6:00-22:00，完成1.5-10公里\n\n请同学们积极参与！', 'notice', 1, 1, NOW(), 1),
('田径场维护通知', '田径场将于3月15日-3月17日进行维护，期间请使用环校路线进行跑步。', 'notice', 0, 1, NOW(), 1),
('跑步APP更新说明', '校园跑APP已更新至2.0版本，新增路线导航功能，请同学们及时更新。', 'update', 0, 1, NOW(), 1);

-- 插入问卷结果
INSERT INTO survey_results (user_id, frequency, purpose, satisfaction, suggestion) VALUES 
(1, '每周3-4次', '健康锻炼', 5, '希望增加更多跑步路线'),
(2, '每周1-2次', '完成任务', 4, '界面可以更美观一些'),
(3, '每天', '减肥塑形', 5, '非常好用，继续保持'),
(4, '每周3-4次', '健康锻炼', 4, '希望能显示排行榜'),
(5, '每周5次以上', '比赛训练', 5, '功能很完善');
