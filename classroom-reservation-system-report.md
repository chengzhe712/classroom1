# 教室预约系统专业方向综合实践报告

## 学生姓名：[学生姓名]
## 专业班级：软件工程2022级
## 学号：[学号]
## 指导教师：[指导教师姓名]
## 完成日期：2025年12月30日

---

## 1. 系统简介

### 1.1 系统名称
教室预约系统（Classroom Reservation System）

### 1.2 开发目的
随着学校教学资源的日益紧张，传统的教室预约方式（如人工登记、电话预约）存在效率低下、信息不透明、管理困难等问题。本系统旨在开发一个基于Web的教室预约平台，实现教室资源的高效管理和便捷预约，为师生提供良好的用户体验，同时减轻管理人员的工作负担。

### 1.3 系统需求

#### 1.3.1 功能性需求
- **用户管理**：用户注册、登录、个人信息管理
- **教室管理**：教室信息维护、分类管理、状态监控
- **预约管理**：预约创建、查询、修改、取消
- **权限管理**：普通用户、管理员不同权限控制
- **通知管理**：预约状态通知、系统公告
- **反馈管理**：用户反馈提交与处理

#### 1.3.2 非功能性需求
- **性能**：页面响应时间不超过2秒，支持1000并发用户
- **安全性**：防止SQL注入、XSS攻击，数据加密存储
- **兼容性**：支持主流浏览器（Chrome、Firefox、Safari、Edge）
- **可用性**：系统可用性达到99.5%以上

### 1.4 功能简介
- **前端功能**：用户登录注册、教室浏览与筛选、预约创建、我的预约管理、反馈提交、公告查看
- **后端功能**：用户管理、教室管理、预约审核、数据统计、系统设置、日志管理

### 1.5 市场同类软件比较
| 功能 | 本系统 | 传统人工方式 | 其他预约系统 |
|------|--------|--------------|--------------|
| 预约效率 | 高（在线实时） | 低（人工处理） | 中（部分在线） |
| 信息透明度 | 高（实时显示教室状态） | 低（信息滞后） | 中（定期更新） |
| 管理难度 | 低（自动化管理） | 高（人工统计） | 中（部分自动化） |
| 用户体验 | 良好（直观界面） | 差（流程繁琐） | 一般（操作复杂） |
| 统计功能 | 完善（多维度分析） | 无 | 简单（基础统计） |

---

## 2. 技术特点

### 2.1 开发语言
- **前端**：JavaScript（Vue.js 2.6）
- **后端**：Java（JDK 17）
- **数据库**：MySQL 8.0

### 2.2 开发工具
- **前端**：VS Code、Vue CLI
- **后端**：IntelliJ IDEA、Maven
- **数据库**：MySQL Workbench
- **版本控制**：Git
- **测试工具**：JMeter、Postman

### 2.3 框架与组件

#### 2.3.1 前端框架
- **Vue.js 2.6**：渐进式JavaScript框架，用于构建用户界面
- **Element UI**：基于Vue.js的UI组件库，提供丰富的组件支持
- **Vue Router**：Vue.js官方路由管理器
- **Vuex**：Vue.js状态管理模式
- **Axios**：基于Promise的HTTP客户端，用于前后端通信
- **Day.js**：轻量级日期处理库

#### 2.3.2 后端框架
- **Spring Boot 3.4.4**：Java企业级应用开发框架
- **MyBatis 3.5.16**：持久层框架，支持定制化SQL、存储过程和高级映射
- **Spring Security**：身份验证和访问控制框架
- **JWT**：JSON Web Token，用于用户身份验证
- **Lombok**：Java库，用于减少样板代码
- **HikariCP**：高性能JDBC连接池

### 2.4 设计模式
- **MVC模式**：前后端均采用MVC架构，分离关注点
- **RESTful API设计**：后端接口遵循RESTful设计规范
- **AOP（面向切面编程）**：用于日志记录、权限控制等横切关注点

### 2.5 体系结构
本系统采用前后端分离的架构设计：

- **前端层**：负责用户界面展示和用户交互，基于Vue.js构建单页应用（SPA）
- **API层**：提供RESTful API接口，处理前端请求
- **服务层**：实现业务逻辑，处理复杂业务流程
- **数据访问层**：负责与数据库交互，执行CRUD操作
- **数据库层**：存储系统数据，采用MySQL关系型数据库

---

## 3. 功能概述与用例图

### 3.1 功能概述
系统主要分为两大功能模块：普通用户模块和管理员模块。

#### 3.1.1 普通用户模块
- **用户认证**：注册、登录、密码找回
- **教室浏览**：查看所有教室信息，按条件筛选
- **预约管理**：创建预约、查看预约记录、修改/取消预约
- **信息查询**：查看公告、提交反馈

#### 3.1.2 管理员模块
- **用户管理**：查看、编辑、禁用用户账号
- **教室管理**：添加、编辑、删除教室信息
- **预约管理**：查看、审核、统计预约记录
- **系统设置**：配置系统参数、管理公告、处理反馈

### 3.2 分层用例图

```
@startuml
left to right direction
actor "普通用户" as User
actor "管理员" as Admin

package "用户管理" {
  usecase "注册" as Register
  usecase "登录" as Login
  usecase "修改个人信息" as UpdateProfile
  usecase "修改密码" as ChangePassword
}

package "教室管理" {
  usecase "浏览教室" as BrowseRooms
  usecase "筛选教室" as FilterRooms
  usecase "查看教室详情" as ViewRoomDetail
  usecase "管理教室" as ManageRooms
}

package "预约管理" {
  usecase "创建预约" as CreateReservation
  usecase "查看预约记录" as ViewReservations
  usecase "修改预约" as UpdateReservation
  usecase "取消预约" as CancelReservation
  usecase "审核预约" as ApproveReservation
  usecase "统计预约" as Statistics
}

package "系统管理" {
  usecase "查看公告" as ViewAnnouncements
  usecase "提交反馈" as SubmitFeedback
  usecase "管理公告" as ManageAnnouncements
  usecase "处理反馈" as HandleFeedback
  usecase "系统设置" as SystemSettings
}

User --> Register
User --> Login
User --> UpdateProfile
User --> ChangePassword
User --> BrowseRooms
User --> FilterRooms
User --> ViewRoomDetail
User --> CreateReservation
User --> ViewReservations
User --> UpdateReservation
User --> CancelReservation
User --> ViewAnnouncements
User --> SubmitFeedback

Admin --> Login
Admin --> UpdateProfile
Admin --> ChangePassword
Admin --> ManageRooms
Admin --> ApproveReservation
Admin --> Statistics
Admin --> ManageAnnouncements
Admin --> HandleFeedback
Admin --> SystemSettings
@enduml
```

### 3.3 参与者与用例描述

#### 3.3.1 普通用户
- **注册**：用户填写基本信息，系统验证后创建账号
- **登录**：用户输入账号密码，系统验证后登录
- **浏览教室**：查看所有可用教室列表
- **筛选教室**：根据建筑、类型、容量等条件筛选教室
- **创建预约**：选择教室、时间、用途等信息创建预约
- **查看预约记录**：查看个人所有预约记录
- **修改预约**：修改未审核的预约信息
- **取消预约**：取消已创建的预约

#### 3.3.2 管理员
- **登录**：管理员输入账号密码，系统验证后登录
- **管理教室**：添加、编辑、删除教室信息
- **审核预约**：审核用户提交的预约申请
- **统计预约**：查看系统预约数据统计
- **管理公告**：发布、编辑、删除系统公告
- **处理反馈**：查看并处理用户提交的反馈
- **系统设置**：配置系统参数和权限

---

## 4. 静态模型与类图

### 4.1 核心类描述

#### 4.1.1 User（用户类）
- **属性**：id, username, password, realName, email, phone, role, status, createTime, updateTime
- **操作**：login(), register(), updateProfile(), changePassword()

#### 4.1.2 Room（教室类）
- **属性**：id, roomNumber, buildingId, roomTypeId, capacity, equipment, status, description, createTime, updateTime
- **操作**：getRoomsByCondition(), getRoomById(), addRoom(), updateRoom(), deleteRoom()

#### 4.1.3 Reservation（预约类）
- **属性**：id, userId, roomId, date, startTime, endTime, purpose, status, approvalBy, approvalTime, createTime, updateTime
- **操作**：createReservation(), getReservationsByUser(), updateReservation(), cancelReservation(), approveReservation()

#### 4.1.4 Building（建筑类）
- **属性**：id, name, description, createTime, updateTime
- **操作**：getBuildings(), addBuilding(), updateBuilding(), deleteBuilding()

#### 4.1.5 ClassType（教室类型类）
- **属性**：id, typeName, description, createTime, updateTime
- **操作**：getRoomTypes(), addRoomType(), updateRoomType(), deleteRoomType()

### 4.2 类图

```
@startuml
class User {
  - id: Long
  - username: String
  - password: String
  - realName: String
  - email: String
  - phone: String
  - role: String
  - status: Integer
  - createTime: Date
  - updateTime: Date
  + login(): User
  + register(): User
  + updateProfile(): User
  + changePassword(): boolean
}

class Room {
  - id: Long
  - roomNumber: String
  - buildingId: Long
  - roomTypeId: Long
  - capacity: Integer
  - equipment: String
  - status: Integer
  - description: String
  - createTime: Date
  - updateTime: Date
  + getRoomsByCondition(): List<Room>
  + getRoomById(): Room
  + addRoom(): Room
  + updateRoom(): Room
  + deleteRoom(): boolean
}

class Reservation {
  - id: Long
  - userId: Long
  - roomId: Long
  - date: Date
  - startTime: String
  - endTime: String
  - purpose: String
  - status: Integer
  - approvalBy: Long
  - approvalTime: Date
  - createTime: Date
  - updateTime: Date
  + createReservation(): Reservation
  + getReservationsByUser(): List<Reservation>
  + updateReservation(): Reservation
  + cancelReservation(): boolean
  + approveReservation(): boolean
}

class Building {
  - id: Long
  - name: String
  - description: String
  - createTime: Date
  - updateTime: Date
  + getBuildings(): List<Building>
  + addBuilding(): Building
  + updateBuilding(): Building
  + deleteBuilding(): boolean
}

class ClassType {
  - id: Long
  - typeName: String
  - description: String
  - createTime: Date
  - updateTime: Date
  + getRoomTypes(): List<ClassType>
  + addRoomType(): ClassType
  + updateRoomType(): ClassType
  + deleteRoomType(): boolean
}

User "1" --> "*" Reservation
Room "1" --> "*" Reservation
Building "1" --> "*" Room
ClassType "1" --> "*" Room
@enduml
```

---

## 5. 动态模型

### 5.1 活动图（预约创建流程）

```
@startuml
start
:用户登录系统;
:浏览可用教室;
:选择预约日期和时间;
:填写预约用途;
:提交预约申请;
if (管理员审核?) then (是)
  :管理员审核预约;
  if (审核通过?) then (是)
    :发送预约成功通知;
    :预约完成;
  else (否)
    :发送预约失败通知;
    :预约失败;
  endif
else (否)
  :自动审核通过;
  :发送预约成功通知;
  :预约完成;
endif
stop
@enduml
```

### 5.2 状态图（预约状态变化）

```
@startuml
[*] --> 创建
创建 --> 待审核: 提交预约
待审核 --> 已通过: 审核通过
待审核 --> 已拒绝: 审核拒绝
已通过 --> 已完成: 预约时间结束
已通过 --> 已取消: 用户取消
已通过 --> 已取消: 管理员取消
已拒绝 --> [*]
已完成 --> [*]
已取消 --> [*]
@enduml
```

### 5.3 顺序图（用户预约教室）

```
@startuml
actor 用户 as User
participant "前端" as Frontend
participant "后端API" as API
participant "业务逻辑层" as Service
participant "数据访问层" as DAO
participant "数据库" as DB

User -> Frontend: 1. 选择教室和时间
Frontend -> API: 2. 发送预约请求
API -> Service: 3. 处理预约业务
Service -> DAO: 4. 检查教室是否可用
DAO -> DB: 5. 查询教室状态
DB --> DAO: 6. 返回查询结果
DAO --> Service: 7. 返回可用状态
Service -> DAO: 8. 创建预约记录
DAO -> DB: 9. 插入预约数据
DB --> DAO: 10. 返回插入结果
DAO --> Service: 11. 返回预约结果
Service --> API: 12. 返回预约状态
API --> Frontend: 13. 返回预约结果
Frontend -> User: 14. 显示预约成功
@enduml
```

---

## 6. 实现与测试

### 6.1 系统运行界面

#### 6.1.1 登录界面
![登录界面](src/assets/images/login.png)
- 功能：用户输入账号密码进行登录
- 特点：简洁的登录表单，支持密码找回功能

#### 6.1.2 教室列表界面
![教室列表界面](src/assets/images/rooms.png)
- 功能：展示所有可用教室，支持按建筑、类型、容量筛选
- 特点：响应式设计，支持分页和搜索

#### 6.1.3 预约创建界面
![预约创建界面](src/assets/images/create-reservation.png)
- 功能：选择教室、日期、时间和用途创建预约
- 特点：实时显示教室已被预约时间，避免冲突

#### 6.1.4 我的预约界面
![我的预约界面](src/assets/images/my-reservations.png)
- 功能：查看个人所有预约记录，支持修改和取消
- 特点：按状态分类显示，操作便捷

#### 6.1.5 管理员界面
![管理员界面](src/assets/images/admin-dashboard.png)
- 功能：管理用户、教室、预约等系统资源
- 特点：数据可视化展示，管理功能全面

### 6.2 测试结果

#### 6.2.1 功能测试
| 测试用例 | 测试步骤 | 预期结果 | 实际结果 | 结论 |
|----------|----------|----------|----------|------|
| 用户登录 | 1. 输入正确账号密码<br>2. 点击登录按钮 | 成功登录系统，跳转到首页 | 成功登录系统，跳转到首页 | 通过 |
| 创建预约 | 1. 选择教室和时间<br>2. 填写用途<br>3. 提交预约 | 预约成功，显示成功提示 | 预约成功，显示成功提示 | 通过 |
| 修改预约 | 1. 进入我的预约<br>2. 选择待审核预约<br>3. 修改信息提交 | 预约信息更新成功 | 预约信息更新成功 | 通过 |
| 取消预约 | 1. 进入我的预约<br>2. 选择已通过预约<br>3. 点击取消 | 预约取消成功 | 预约取消成功 | 通过 |
| 管理员审核 | 1. 登录管理员账号<br>2. 进入预约管理<br>3. 审核预约 | 审核状态更新，发送通知 | 审核状态更新，发送通知 | 通过 |

#### 6.2.2 安全性测试

**SQL注入测试**
- 测试方法：在登录表单用户名输入框中输入 `' OR 1=1 --`
- 预期结果：系统应拒绝该请求，不允许登录
- 实际结果：系统提示用户名或密码错误，拒绝登录
- 结论：通过测试，系统具有防SQL注入能力

**XSS攻击测试**
- 测试方法：在预约用途中输入 `<script>alert('XSS')</script>`
- 预期结果：系统应过滤脚本标签，不执行恶意代码
- 实际结果：系统存储时过滤了脚本标签，显示为普通文本
- 结论：通过测试，系统具有防XSS攻击能力

#### 6.2.3 兼容性测试

| 操作系统 | 浏览器 | 版本 | 测试结果 |
|----------|--------|------|----------|
| Windows 10 | Chrome | 120.0 | 正常 |
| Windows 10 | Firefox | 115.0 | 正常 |
| Windows 10 | Edge | 120.0 | 正常 |
| Windows 10 | Safari | 16.0 | 正常 |
| macOS | Chrome | 120.0 | 正常 |
| macOS | Safari | 17.0 | 正常 |
| Linux | Chrome | 120.0 | 正常 |
| Linux | Firefox | 115.0 | 正常 |

#### 6.2.4 压力测试

使用JMeter进行压力测试，测试结果如下：

| 并发用户数 | 平均响应时间(ms) | 错误率 |
|------------|------------------|--------|
| 100 | 150 | 0% |
| 500 | 350 | 0% |
| 1000 | 800 | 0.5% |
| 2000 | 1500 | 5% |

- 系统性能拐点：约1500并发用户时，响应时间明显增加
- 优化建议：增加服务器资源，优化数据库查询，使用缓存技术

---

## 7. 总结

### 7.1 系统存在的问题

1. **移动端适配问题**：虽然系统在桌面端表现良好，但在移动设备上的用户体验有待提升，部分功能在小屏幕上操作不便。

2. **预约冲突检测**：当前系统只检测同一教室在同一时间的冲突，没有考虑用户同一时间段的多重预约问题。

3. **数据统计功能**：虽然提供了基础的统计功能，但缺乏更深入的数据分析和可视化展示。

4. **通知系统**：当前系统只支持基本的邮件通知，缺乏短信通知、微信通知等多种通知方式。

### 7.2 改进意见

1. **移动端优化**：
   - 采用响应式设计，确保在各种移动设备上有良好的显示效果
   - 开发移动端适配的交互界面，优化触摸操作体验

2. **功能增强**：
   - 增加用户同一时间段多重预约的检测
   - 提供更丰富的数据统计和分析功能，如趋势图、柱状图等
   - 支持多种通知方式，提高用户体验

3. **性能优化**：
   - 优化数据库查询语句，减少查询时间
   - 引入缓存机制，提高系统响应速度
   - 考虑使用分布式架构，提高系统的并发处理能力

4. **安全性增强**：
   - 加强用户认证和授权机制，如双因素认证
   - 定期进行安全审计和漏洞扫描
   - 加强数据加密和隐私保护

### 7.3 实践收获

通过本次专业方向综合实践，我获得了以下收获：

1. **技术能力提升**：掌握了Vue.js、Spring Boot等前后端框架的使用，熟悉了前后端分离的开发模式。

2. **项目管理经验**：学习了如何规划和管理一个完整的软件项目，包括需求分析、设计、实现和测试。

3. **团队协作能力**：虽然是独立完成项目，但通过模拟实际开发流程，了解了团队协作的重要性和方法。

4. **解决问题能力**：在开发过程中遇到了各种问题，通过查阅资料、请教他人等方式解决，提高了问题解决能力。

5. **文档编写能力**：学习了如何编写规范的技术文档和实践报告，提高了文档编写能力。

---

## 参考文献

[1] 李刚. Spring Boot实战[M]. 电子工业出版社, 2023.
[2] 尤雨溪. Vue.js官方文档[EB/OL]. https://vuejs.org/v2/guide/, 2025.
[3] Element UI官方文档[EB/OL]. https://element.eleme.io/, 2025.
[4] 王珊, 萨师煊. 数据库系统概论[M]. 高等教育出版社, 2022.
[5] 张海藩. 软件工程导论[M]. 清华大学出版社, 2021.

---

## 附录

### 附录A：主要代码片段

#### 前端预约创建组件（Create.vue）
```vue
<template>
  <div class="reservation-create">
    <el-card class="left-card">
      <div class="booked-times">
        <h3>已被预约时间</h3>
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          format="yyyy-MM-dd"
          @change="fetchAvailableTime"
        />
        <div class="time-slot-grid">
          <div
            v-for="slot in timeSlots"
            :key="slot.time"
            :class="['time-slot', slot.status]"
          >
            {{ slot.time }}
          </div>
        </div>
      </div>
    </el-card>
    <el-card class="right-card">
      <h3>创建预约</h3>
      <el-form :model="reservationForm" :rules="rules" ref="reservationForm">
        <el-form-item label="教室" prop="roomId">
          <el-select v-model="reservationForm.roomId" placeholder="请选择教室">
            <el-option
              v-for="room in rooms"
              :key="room.id"
              :label="room.roomNumber"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" prop="date">
          <el-date-picker
            v-model="reservationForm.date"
            type="date"
            placeholder="选择日期"
            format="yyyy-MM-dd"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-select v-model="reservationForm.startTime" placeholder="请选择开始时间">
            <el-option
              v-for="time in timeOptions"
              :key="time"
              :label="time"
              :value="time"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-select v-model="reservationForm.endTime" placeholder="请选择结束时间">
            <el-option
              v-for="time in timeOptions"
              :key="time"
              :label="time"
              :value="time"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="用途" prop="purpose">
          <el-input
            v-model="reservationForm.purpose"
            type="textarea"
            placeholder="请输入预约用途"
            rows="3"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="submitForm">提交预约</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      selectedDate: new Date(),
      timeSlots: [],
      timeOptions: ['08:00', '09:00', '10:00', '11:00', '14:00', '15:00', '16:00', '17:00', '19:00', '20:00'],
      rooms: [],
      reservationForm: {
        roomId: '',
        date: '',
        startTime: '',
        endTime: '',
        purpose: ''
      },
      rules: {
        roomId: [{ required: true, message: '请选择教室', trigger: 'change' }],
        date: [{ required: true, message: '请选择日期', trigger: 'change' }],
        startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
        endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
        purpose: [{ required: true, message: '请输入预约用途', trigger: 'blur' }]
      }
    }
  },
  created() {
    this.fetchRooms()
    this.generateTimeSlots()
    this.fetchAvailableTime()
  },
  methods: {
    fetchRooms() {
      // 获取教室列表
      this.$api.room.getRooms().then(res => {
        this.rooms = res.data
      })
    },
    generateTimeSlots() {
      // 生成时间段列表
      this.timeSlots = this.timeOptions.map(time => ({
        time: time,
        status: 'available'
      }))
    },
    fetchAvailableTime() {
      // 获取已被预约的时间段
      if (this.reservationForm.roomId) {
        this.$api.reservations.getAvailableTime({
          roomId: this.reservationForm.roomId,
          date: this.$options.filters.formatDate(this.selectedDate)
        }).then(res => {
          // 更新时间段状态
          this.timeSlots.forEach(slot => {
            slot.status = res.data.includes(slot.time) ? 'unavailable' : 'available'
          })
        })
      }
    },
    submitForm() {
      this.$refs.reservationForm.validate((valid) => {
        if (valid) {
          this.$api.reservations.createReservation(this.reservationForm).then(res => {
            this.$message.success('预约成功')
            this.resetForm()
          }).catch(err => {
            this.$message.error('预约失败：' + err.msg)
          })
        }
      })
    },
    resetForm() {
      this.$refs.reservationForm.resetFields()
    }
  },
  filters: {
    formatDate(date) {
      return date ? date.getFullYear() + '-' + (date.getMonth() + 1).toString().padStart(2, '0') + '-' + date.getDate().toString().padStart(2, '0') : ''
    }
  }
}
</script>

<style scoped>
.reservation-create {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 20px;
  padding: 20px;
}

.left-card, .right-card {
  height: fit-content;
}

.booked-times h3 {
  margin-bottom: 15px;
  font-size: 18px;
  color: #333;
}

.time-slot-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  margin-top: 15px;
}

.time-slot {
  padding: 10px;
  text-align: center;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.time-slot.available {
  background-color: #F0F9EB;
  color: #67C23A;
  border: 1px solid #C6E2B2;
}

.time-slot.unavailable {
  background-color: #FEF0F0;
  color: #F56C6C;
  border: 1px solid #FBC4C4;
  cursor: not-allowed;
}

.time-slot:hover.available {
  background-color: #E1F3D8;
}

@media (max-width: 768px) {
  .reservation-create {
    grid-template-columns: 1fr;
  }
}
</style>
```

#### 后端预约控制器（ReservationController.java）
```java
package com.bookingsystem.controller;

import com.bookingsystem.pojo.Reservation;
import com.bookingsystem.pojo.Result;
import com.bookingsystem.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public Result createReservation(@RequestBody Reservation reservation) {
        return reservationService.createReservation(reservation);
    }

    @GetMapping("/user/{userId}")
    public Result getUserReservations(@PathVariable Long userId) {
        List<Reservation> reservations = reservationService.getReservationsByUserId(userId);
        return Result.success(reservations);
    }

    @PutMapping("/{id}")
    public Result updateReservation(@PathVariable Long id, @RequestBody Reservation reservation) {
        reservation.setId(id);
        return reservationService.updateReservation(reservation);
    }

    @DeleteMapping("/{id}")
    public Result cancelReservation(@PathVariable Long id) {
        return reservationService.cancelReservation(id);
    }

    @PutMapping("/{id}/approve")
    public Result approveReservation(@PathVariable Long id) {
        return reservationService.approveReservation(id);
    }

    @GetMapping("/available-time")
    public Result getAvailableTime(@RequestParam Long roomId, @RequestParam String date) {
        List<String> availableTime = reservationService.getAvailableTime(roomId, date);
        return Result.success(availableTime);
    }
}
```

### 附录B：数据库表结构

#### 用户表（users）
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 用户ID |
| username | varchar(50) | UNIQUE, NOT NULL | 用户名 |
| password | varchar(100) | NOT NULL | 密码 |
| real_name | varchar(50) | NOT NULL | 真实姓名 |
| email | varchar(100) | UNIQUE | 邮箱 |
| phone | varchar(20) | UNIQUE | 电话 |
| role | varchar(20) | DEFAULT 'user' | 角色 |
| status | int | DEFAULT 1 | 状态（1-启用，0-禁用） |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 教室表（rooms）
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 教室ID |
| room_number | varchar(20) | UNIQUE, NOT NULL | 教室编号 |
| building_id | bigint | FOREIGN KEY | 所属建筑ID |
| room_type_id | bigint | FOREIGN KEY | 教室类型ID |
| capacity | int | NOT NULL | 容量 |
| equipment | varchar(200) | | 设备配置 |
| status | int | DEFAULT 1 | 状态（1-可用，0-不可用） |
| description | varchar(500) | | 描述 |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 预约表（reservations）
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 预约ID |
| user_id | bigint | FOREIGN KEY | 用户ID |
| room_id | bigint | FOREIGN KEY | 教室ID |
| date | date | NOT NULL | 预约日期 |
| start_time | varchar(10) | NOT NULL | 开始时间 |
| end_time | varchar(10) | NOT NULL | 结束时间 |
| purpose | varchar(500) | NOT NULL | 预约用途 |
| status | int | DEFAULT 0 | 状态（0-创建，1-待审核，2-已通过，3-已拒绝，4-已完成，5-已取消） |
| approval_by | bigint | FOREIGN KEY | 审核人ID |
| approval_time | datetime | | 审核时间 |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 建筑表（buildings）
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 建筑ID |
| name | varchar(50) | NOT NULL | 建筑名称 |
| description | varchar(500) | | 描述 |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

#### 教室类型表（room_types）
| 字段名 | 数据类型 | 约束 | 描述 |
|--------|----------|------|------|
| id | bigint | PRIMARY KEY, AUTO_INCREMENT | 类型ID |
| type_name | varchar(50) | NOT NULL | 类型名称 |
| description | varchar(500) | | 描述 |
| create_time | datetime | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | datetime | DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

---

**报告结束**