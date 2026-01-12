create table easychat.t_interest
(
    id       smallint auto_increment comment '标签 ID'
        primary key,
    name     varchar(50) not null comment '标签名称',
    category varchar(50) null comment '标签分类',
    constraint name
        unique (name)
);

create table easychat.t_user
(
    id            bigint auto_increment comment '主键，用户唯一标识符'
        primary key,
    phone_number  varchar(20)                           null comment '电话号码 (用于登录/注册)',
    email         varchar(100)                          null comment '邮箱地址',
    password_hash varchar(255)                          not null comment '加密后的密码 (如 BCrypt)',
    status        varchar(20) default 'ACTIVE'          not null comment '账号状态 (ACTIVE, BANNED, PENDING)',
    created_at    timestamp   default CURRENT_TIMESTAMP not null comment '注册时间',
    updated_at    timestamp                             null on update CURRENT_TIMESTAMP comment '最后更新时间',
    constraint email
        unique (email),
    constraint phone_number
        unique (phone_number)
);

create table easychat.t_conversation
(
    id                bigint auto_increment comment '会话ID'
        primary key,
    user1_id          bigint                              not null comment '用户1 ID (较小的ID)',
    user2_id          bigint                              not null comment '用户2 ID (较大的ID)',
    last_message_id   bigint                              null comment '最后一条消息ID',
    last_message_time timestamp                           null comment '最后消息时间',
    created_at        timestamp default CURRENT_TIMESTAMP not null comment '创建时间',
    updated_at        timestamp                           null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_users
        unique (user1_id, user2_id),
    constraint t_conversation_ibfk_1
        foreign key (user1_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_conversation_ibfk_2
        foreign key (user2_id) references easychat.t_user (id)
            on delete cascade
)
    comment '会话表';

create index idx_user1_time
    on easychat.t_conversation (user1_id, last_message_time);

create index idx_user2_time
    on easychat.t_conversation (user2_id, last_message_time);

create table easychat.t_conversation_member
(
    id                   bigint auto_increment comment '主键'
        primary key,
    conversation_id      bigint                              not null comment '会话ID',
    user_id              bigint                              not null comment '用户ID',
    unread_count         int       default 0                 not null comment '未读消息数',
    last_read_message_id bigint                              null comment '最后已读消息ID',
    last_read_at         timestamp                           null comment '最后阅读时间',
    joined_at            timestamp default CURRENT_TIMESTAMP not null comment '加入时间',
    constraint uk_conversation_user
        unique (conversation_id, user_id),
    constraint t_conversation_member_ibfk_1
        foreign key (conversation_id) references easychat.t_conversation (id)
            on delete cascade,
    constraint t_conversation_member_ibfk_2
        foreign key (user_id) references easychat.t_user (id)
            on delete cascade
)
    comment '会话成员表';

create index idx_unread
    on easychat.t_conversation_member (user_id, unread_count);

create index idx_user
    on easychat.t_conversation_member (user_id);

create table easychat.t_follow
(
    id           bigint auto_increment comment '主键'
        primary key,
    follower_id  bigint                              not null comment '关注发起者的用户 ID',
    following_id bigint                              not null comment '被关注目标的用户 ID',
    created_at   timestamp default CURRENT_TIMESTAMP not null comment '关注时间',
    constraint uk_follower_following
        unique (follower_id, following_id),
    constraint t_follow_ibfk_1
        foreign key (follower_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_follow_ibfk_2
        foreign key (following_id) references easychat.t_user (id)
            on delete cascade
);

create index following_id
    on easychat.t_follow (following_id);

create table easychat.t_friend
(
    id         bigint auto_increment comment '主键'
        primary key,
    user_id    bigint                              not null comment '用户ID',
    friend_id  bigint                              not null comment '好友ID',
    remark     varchar(50)                         null comment '好友备注',
    created_at timestamp default CURRENT_TIMESTAMP not null comment '添加时间',
    constraint uk_user_friend
        unique (user_id, friend_id),
    constraint t_friend_ibfk_1
        foreign key (user_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_friend_ibfk_2
        foreign key (friend_id) references easychat.t_user (id)
            on delete cascade
)
    comment '好友关系表';

create index idx_friend_id
    on easychat.t_friend (friend_id);

create index idx_user_id
    on easychat.t_friend (user_id);

create table easychat.t_friend_request
(
    id           bigint auto_increment comment '主键'
        primary key,
    from_user_id bigint                                not null comment '发起者ID',
    to_user_id   bigint                                not null comment '接收者ID',
    message      varchar(200)                          null comment '请求消息',
    status       varchar(20) default 'PENDING'         not null comment '状态：PENDING/ACCEPTED/REJECTED',
    created_at   timestamp   default CURRENT_TIMESTAMP not null comment '创建时间',
    updated_at   timestamp                             null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint uk_from_to
        unique (from_user_id, to_user_id),
    constraint t_friend_request_ibfk_1
        foreign key (from_user_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_friend_request_ibfk_2
        foreign key (to_user_id) references easychat.t_user (id)
            on delete cascade
)
    comment '好友请求表';

create index idx_from_user
    on easychat.t_friend_request (from_user_id);

create index idx_to_user_status
    on easychat.t_friend_request (to_user_id, status);

create table easychat.t_like_swipe
(
    id         bigint auto_increment comment '主键'
        primary key,
    swiper_id  bigint                              not null comment '操作者用户 ID',
    target_id  bigint                              not null comment '被操作者用户 ID',
    action     varchar(10)                         not null comment '操作类型 (LIKE, SKIP, SUPER_LIKE)',
    created_at timestamp default CURRENT_TIMESTAMP not null comment '操作时间',
    constraint uk_swiper_target
        unique (swiper_id, target_id),
    constraint t_like_swipe_ibfk_1
        foreign key (swiper_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_like_swipe_ibfk_2
        foreign key (target_id) references easychat.t_user (id)
            on delete cascade
);

create index target_id
    on easychat.t_like_swipe (target_id);

create table easychat.t_match
(
    id         bigint auto_increment comment '主键'
        primary key,
    user1_id   bigint                                not null comment '匹配双方 ID (约定 user1_id < user2_id)',
    user2_id   bigint                                not null comment '匹配双方 ID',
    match_time timestamp   default CURRENT_TIMESTAMP not null comment '匹配成功时间',
    status     varchar(20) default 'ACTIVE'          not null comment '关系状态 (ACTIVE, CLOSED, BLOCKED)',
    constraint uk_match_pair
        unique (user1_id, user2_id),
    constraint t_match_ibfk_1
        foreign key (user1_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_match_ibfk_2
        foreign key (user2_id) references easychat.t_user (id)
            on delete cascade
);

create index user2_id
    on easychat.t_match (user2_id);

create table easychat.t_message
(
    id              bigint auto_increment comment '消息ID'
        primary key,
    conversation_id bigint                                not null comment '会话ID',
    sender_id       bigint                                not null comment '发送者ID',
    receiver_id     bigint                                not null comment '接收者ID',
    content         text                                  not null comment '消息内容',
    message_type    varchar(20) default 'TEXT'            not null comment '消息类型 (TEXT, IMAGE, VOICE, FILE)',
    status          varchar(20) default 'SENT'            not null comment '消息状态 (SENDING, SENT, DELIVERED, READ, FAILED)',
    created_at      timestamp   default CURRENT_TIMESTAMP not null comment '发送时间',
    updated_at      timestamp                             null on update CURRENT_TIMESTAMP comment '更新时间',
    constraint t_message_ibfk_1
        foreign key (sender_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_message_ibfk_2
        foreign key (receiver_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_message_ibfk_3
        foreign key (conversation_id) references easychat.t_conversation (id)
            on delete cascade
)
    comment '消息表';

create index idx_conversation_time
    on easychat.t_message (conversation_id, created_at);

create index idx_receiver
    on easychat.t_message (receiver_id);

create index idx_sender
    on easychat.t_message (sender_id);

create index idx_status
    on easychat.t_message (status);

create table easychat.t_message_read
(
    id         bigint auto_increment comment '主键'
        primary key,
    message_id bigint                              not null comment '消息ID',
    user_id    bigint                              not null comment '用户ID',
    read_at    timestamp default CURRENT_TIMESTAMP not null comment '阅读时间',
    constraint uk_message_user
        unique (message_id, user_id),
    constraint t_message_read_ibfk_1
        foreign key (message_id) references easychat.t_message (id)
            on delete cascade,
    constraint t_message_read_ibfk_2
        foreign key (user_id) references easychat.t_user (id)
            on delete cascade
)
    comment '消息已读状态表';

create index idx_message
    on easychat.t_message_read (message_id);

create index idx_user
    on easychat.t_message_read (user_id);

create table easychat.t_profile
(
    id             bigint auto_increment comment '主键'
        primary key,
    user_id        bigint      not null comment '外键，关联用户表',
    nickname       varchar(50) not null comment '昵称',
    gender         varchar(10) not null comment '性别 (MALE, FEMALE, OTHER)',
    date_of_birth  date        not null comment '出生日期',
    city           varchar(50) null comment '所在城市/区域',
    bio            text        null comment '自我介绍',
    photos         json        null comment '存储照片URL列表（需序列化）',
    last_active_at timestamp   null comment '上次活跃时间',
    constraint user_id
        unique (user_id),
    constraint t_profile_ibfk_1
        foreign key (user_id) references easychat.t_user (id)
            on delete cascade
);

create table easychat.t_user_interest
(
    user_id     bigint   not null comment '用户 ID',
    interest_id smallint not null comment '兴趣标签 ID',
    primary key (user_id, interest_id),
    constraint t_user_interest_ibfk_1
        foreign key (user_id) references easychat.t_user (id)
            on delete cascade,
    constraint t_user_interest_ibfk_2
        foreign key (interest_id) references easychat.t_interest (id)
            on delete cascade
);

create index interest_id
    on easychat.t_user_interest (interest_id);

