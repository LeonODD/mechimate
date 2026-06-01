CREATE DATABASE IF NOT EXISTS mechimate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE mechimate;

CREATE TABLE IF NOT EXISTS conversations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会话ID',
    user_id VARCHAR(64) NOT NULL COMMENT '用户ID',
    user_name VARCHAR(100) COMMENT '用户姓名',
    user_type VARCHAR(20) NOT NULL COMMENT '用户类型（新生/工作人员/管理员）',
    status VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT '会话状态',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME NOT NULL COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_user_type (user_type),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话表';

CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '消息ID',
    conversation_id BIGINT NOT NULL COMMENT '关联会话ID',
    role VARCHAR(20) NOT NULL COMMENT '角色（user/assistant）',
    content TEXT NOT NULL COMMENT '消息内容',
    intent VARCHAR(100) COMMENT '识别的意图',
    source VARCHAR(100) COMMENT '回答来源（知识库/大模型）',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    INDEX idx_conversation_id (conversation_id),
    INDEX idx_role (role),
    CONSTRAINT fk_messages_conversation FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

CREATE TABLE IF NOT EXISTS faq (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '问题ID',
    question VARCHAR(500) NOT NULL COMMENT '问题描述',
    answer TEXT NOT NULL COMMENT '标准答案',
    category VARCHAR(50) NOT NULL COMMENT '分类（报到/专业/生活/政策/军训）',
    keywords VARCHAR(200) COMMENT '关键词',
    views INT DEFAULT 0 COMMENT '查看次数',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME NOT NULL COMMENT '更新时间',
    INDEX idx_category (category),
    FULLTEXT INDEX idx_faq_search (question, answer, keywords)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='常见问题表';

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '通知ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT NOT NULL COMMENT '通知内容',
    target_group VARCHAR(50) NOT NULL COMMENT '目标群体（全体/本科生/研究生）',
    priority VARCHAR(20) DEFAULT 'normal' COMMENT '优先级（high/normal/low）',
    status VARCHAR(20) DEFAULT 'pending' COMMENT '状态（pending/sent）',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    sent_at DATETIME COMMENT '发送时间',
    INDEX idx_target_group (target_group),
    INDEX idx_priority (priority),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知表';

CREATE TABLE IF NOT EXISTS knowledge_base (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '知识ID',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content LONGTEXT NOT NULL COMMENT '内容',
    category VARCHAR(50) NOT NULL COMMENT '分类',
    tags VARCHAR(200) COMMENT '标签',
    source_file VARCHAR(200) COMMENT '来源文件',
    created_at DATETIME NOT NULL COMMENT '创建时间',
    updated_at DATETIME NOT NULL COMMENT '更新时间',
    INDEX idx_category (category),
    FULLTEXT INDEX idx_knowledge_search (title, content, tags)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识库表';

INSERT INTO faq (question, answer, category, keywords, created_at, updated_at) VALUES 
('报到时间是什么时候？', '2024年本科新生报到时间为9月8日-9月9日，研究生新生报到时间为9月10日-9月11日。请携带录取通知书、身份证等相关材料准时到校。', '报到', '报到时间,入学时间', NOW(), NOW()),
('宿舍是如何分配的？', '宿舍由学院根据专业、班级统一分配，4人/间，配有独立卫生间、空调、书桌等设施。可以在迎新系统中查询宿舍分配结果。', '生活', '宿舍分配,住宿', NOW(), NOW()),
('机电学院有哪些本科专业？', '机电工程学院本科专业包括：机械工程、机械电子工程、工业工程、测控技术与仪器。各专业均为国家级或省级特色专业。', '专业', '专业设置,本科专业', NOW(), NOW()),
('奖学金有哪些种类？', '学校设立多种奖学金：国家奖学金（8000元/年）、国家励志奖学金（5000元/年）、校一等奖学金（3000元/年）、校二等奖学金（2000元/年）、校三等奖学金（1000元/年）等。', '政策', '奖学金,助学金', NOW(), NOW()),
('军训安排是怎样的？', '军训通常在开学后进行，为期约2周。内容包括队列训练、军事理论学习、内务整理等。请准备舒适的运动鞋和防晒用品。', '军训', '军训时间,军训内容', NOW(), NOW()),
('如何办理校园卡？', '新生报到时在学院报到处领取校园卡，初始密码为身份证后六位。校园卡可用于就餐、借书、门禁等，可在校园卡服务中心办理挂失、充值等业务。', '生活', '校园卡,一卡通', NOW(), NOW()),
('转专业的条件是什么？', '大一学年成绩排名专业前30%的学生可申请转专业，需通过转入学院的考核。转专业申请时间通常在大一第二学期末。', '政策', '转专业,专业调整', NOW(), NOW()),
('报到需要携带哪些材料？', '请携带：录取通知书、身份证及复印件、高中毕业证、免冠证件照（一寸、二寸各若干）、户口迁移证（自愿）、党团组织关系证明、费用相关凭证等。', '报到', '报到材料,入学材料', NOW(), NOW()),
('食堂分布在哪里？', '学校有多个食堂：西院一食堂、西院二食堂、东院学生食堂、南湖食堂等。各食堂提供不同风味的餐饮，支持校园卡和移动支付。', '生活', '食堂,餐饮', NOW(), NOW()),
('研究生培养方案在哪里查看？', '研究生培养方案可在学院官网"教学培养"栏目查看，也可咨询研究生辅导员获取纸质版。培养方案包含课程设置、学分要求、开题答辩等重要信息。', '专业', '培养方案,研究生', NOW(), NOW());

INSERT INTO notifications (title, content, target_group, priority, status, created_at) VALUES 
('2024级新生报到须知', '亲爱的2024级新生：欢迎来到武汉理工大学机电工程学院！报到时间为9月8日-9月9日，请提前做好准备。详情请查看迎新系统。', '全体', 'high', 'pending', NOW()),
('军训安排通知', '2024级新生军训将于9月12日开始，为期14天。请于9月10日下午到学院办公室领取军训服装。', '全体', 'normal', 'pending', NOW()),
('新生见面会通知', '学院将于9月11日下午3点在西院大礼堂举行新生见面会，请全体新生准时参加。', '全体', 'normal', 'pending', NOW());

INSERT INTO knowledge_base (title, content, category, tags, created_at, updated_at) VALUES 
('机电工程学院简介', '武汉理工大学机电工程学院始建于1958年，是学校最早设立的院系之一。学院现有教职工200余人，其中教授45人，副教授78人。学院拥有机械工程一级学科博士点、博士后流动站，机械工程、仪器科学与技术、工业工程三个一级学科硕士点。', '专业', '学院简介,历史', NOW(), NOW()),
('机械工程专业培养方案', '机械工程专业培养具备机械设计、制造、自动化等方面知识与应用能力的高级工程技术人才。主要课程包括：机械设计、机械原理、工程力学、液压传动、数控技术、CAD/CAM等。', '专业', '机械工程,培养方案', NOW(), NOW()),
('校园生活指南', '学校位于武汉市洪山区，交通便利。校园内设有多个食堂、图书馆、体育馆等设施。学生宿舍为4人间，配备空调、独立卫生间等设施。', '生活', '校园生活,设施', NOW(), NOW()),
('奖学金申请指南', '奖学金申请时间通常在每年10月份。申请条件包括：学习成绩优秀、综合素质良好、无违纪记录等。具体要求请查看学生工作处通知。', '政策', '奖学金,申请', NOW(), NOW());