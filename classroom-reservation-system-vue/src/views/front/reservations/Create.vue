<template>
  <div class="create-reservation-container">
    <!-- 顶部导航栏 -->
    <top-navbar></top-navbar>
    
    <div class="content-wrapper">
      <div class="page-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/rooms' }">教室预约</el-breadcrumb-item>
          <el-breadcrumb-item>创建预约</el-breadcrumb-item>
        </el-breadcrumb>
        <h2 class="page-title">创建预约</h2>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="10" animated />
      </div>
      
      <el-row v-else :gutter="20">
        <el-col :xs="24" :sm="24" :md="16">
          <!-- 预约表单卡片 -->
          <el-card class="reservation-form-card" shadow="hover">
            <div slot="header" class="card-header">
              <div class="header-left">
                <i class="el-icon-edit"></i> 填写预约信息
              </div>
              <div class="header-right">
                <el-tag type="primary">{{ room.buildingName || '' }} {{ room.roomName || '' }}</el-tag>
              </div>
            </div>
            
            <el-form 
              :model="reservationForm" 
              :rules="reservationRules" 
              ref="reservationForm" 
              label-width="100px"
              size="medium">
              
              <el-form-item label="预约标题" prop="title">
                <el-input 
                  v-model="reservationForm.title" 
                  placeholder="请输入预约标题，例如：小组讨论会"
                  maxlength="50"
                  show-word-limit>
                </el-input>
              </el-form-item>
              
              <!-- 日期选择 -->
              <el-form-item label="预约日期" prop="selectedDate">
                <el-date-picker
                  v-model="selectedDate"
                  type="date"
                  placeholder="选择预约日期"
                  style="width: 100%"
                  value-format="yyyy-MM-dd"
                  :disabled-date="disabledDate"
                  @change="handleDateChange">
                </el-date-picker>
              </el-form-item>
              
              <!-- 时间段选择 -->
              <el-form-item label="预约时间段" prop="startTime">
                <el-select 
                  v-model="selectedTimeSlotId" 
                  placeholder="请选择预约时间段" 
                  style="width: 100%"
                  @change="handleTimeSlotChange">
                  <el-option 
                    v-for="(slot, index) in availableTimeSlots" 
                    :key="slot.id"
                    :label="slot.startTime + ' - ' + slot.endTime" 
                    :value="slot.id">
                  </el-option>
                </el-select>
              </el-form-item>
              
              <el-row :gutter="20">
                <el-col :span="12">
                  <el-form-item label="预约用途" prop="purpose">
                    <el-select v-model="reservationForm.purpose" placeholder="请选择预约用途" style="width: 100%">
                      <el-option label="教学活动" value="teaching">
                        <i class="el-icon-reading"></i> 教学活动
                      </el-option>
                      <el-option label="学生活动" value="student">
                        <i class="el-icon-user"></i> 学生活动
                      </el-option>
                      <el-option label="会议" value="meeting">
                        <i class="el-icon-message"></i> 会议
                      </el-option>
                      <el-option label="培训" value="training">
                        <i class="el-icon-s-custom"></i> 培训
                      </el-option>
                      <el-option label="其他" value="other">
                        <i class="el-icon-more"></i> 其他
                      </el-option>
                    </el-select>
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="参与人数" prop="attendees">
                    <el-input-number 
                      v-model="reservationForm.attendees" 
                      :min="1" 
                      :max="room.capacity || 999" 
                      style="width: 100%">
                    </el-input-number>
                  </el-form-item>
                </el-col>
              </el-row>
              
              <el-form-item label="设备需求" prop="facilities">
                <el-checkbox-group v-model="reservationForm.facilities" class="facility-checkbox-group">
                  <el-checkbox v-for="(facility, index) in availableFacilities" :key="index" :label="facility.value" border>
                    <i :class="getFacilityIcon(facility.value)"></i> {{ facility.label }}
                  </el-checkbox>
                </el-checkbox-group>
              </el-form-item>
              
              <el-form-item label="联系电话" prop="contactPhone">
                <el-input
                  v-model="reservationForm.contactPhone"
                  placeholder="请输入联系电话"
                  maxlength="20">
                  <i slot="prefix" class="el-icon-phone"></i>
                </el-input>
              </el-form-item>
              
              <el-form-item label="备注说明" prop="remarks">
                <el-input
                  type="textarea"
                  v-model="reservationForm.remarks"
                  placeholder="请输入备注说明（选填）"
                  :rows="3"
                  maxlength="200"
                  show-word-limit>
                </el-input>
              </el-form-item>
              
              <el-form-item class="form-buttons">
                <el-button type="primary" @click="submitReservation" :loading="submitting" class="submit-btn">
                  <i class="el-icon-check"></i> 确认提交
                </el-button>
                <el-button @click="$router.go(-1)">
                  <i class="el-icon-back"></i> 返回
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
        
        <el-col :xs="24" :sm="24" :md="8">
          <!-- 已被预约时间卡片 -->
          <el-card class="availability-card" shadow="hover">
            <div slot="header" class="card-header">
              <i class="el-icon-time"></i> 已被预约时间
            </div>
            
            <div class="date-selector">
              <el-date-picker
                v-model="selectedDate"
                type="date"
                placeholder="选择日期"
                style="width: 100%"
                :picker-options="{ disabledDate: disabledDate }"
                @change="handleDateChange">
              </el-date-picker>
            </div>
            
            <div v-if="loadingTimeSlots" class="time-slots-loading">
              <el-skeleton :rows="5" animated />
            </div>
            
            <div v-else-if="!timeSlots || timeSlots.length === 0" class="no-time-slots">
              <el-empty description="当前日期暂无可用时间段" :image-size="100"></el-empty>
            </div>
            
            <div v-else class="time-slots-list">
              <!-- 添加时间段统计信息 -->
              <div class="time-slots-summary">
                <div class="summary-item">
                  <span class="summary-label">总时间段：</span>
                  <span class="summary-value">{{ timeSlots.length }}</span>
                </div>
                <div class="summary-item available">
                  <span class="summary-label">可用时段：</span>
                  <span class="summary-value">{{ timeSlots.filter(slot => slot.available).length }}</span>
                </div>
                <div class="summary-item booked">
                  <span class="summary-label">已约时段：</span>
                  <span class="summary-value">{{ timeSlots.filter(slot => !slot.available).length }}</span>
                </div>
              </div>

              <el-collapse accordion>
                <el-collapse-item 
                  v-for="(period, index) in timePeriods" 
                  :key="index"
                  :title="period.label"
                  :name="period.value">
                  <div class="time-slot-grid">
                    <div 
                      v-for="slot in getTimeSlotsByPeriod(period.value)" 
                      :key="slot.id"
                      class="time-slot-item"
                      :class="{ 
                        'available': slot.available, 
                        'unavailable': !slot.available 
                      }">
                      <div class="time-slot-info">
                        <span class="time-range">{{ slot.startTime }} - {{ slot.endTime }}</span>
                        <el-tooltip 
                          v-if="!slot.available && slot.conflictReason"
                          :content="slot.conflictReason"
                          placement="top">
                          <i class="el-icon-info warning-icon"></i>
                        </el-tooltip>
                      </div>
                      <el-tag 
                        size="mini" 
                        :type="slot.available ? 'success' : 'danger'">
                        {{ slot.available ? '可用' : '已约' }}
                      </el-tag>
                    </div>
                  </div>
                </el-collapse-item>
              </el-collapse>
            </div>
          </el-card>
          
          <!-- 预约须知卡片 -->
          <el-card class="notice-card" shadow="hover">
            <div slot="header" class="card-header">
              <i class="el-icon-warning"></i> 预约须知
            </div>
            
            <div class="notice-content">
              <ol>
                <li>请至少提前24小时预约教室</li>
                <li>预约成功后将发送确认通知到您的邮箱/手机</li>
                <li>如需取消预约，请至少提前12小时操作</li>
                <li>请按时使用教室，并在使用后保持清洁</li>
                <li>请遵守校园规章制度和文明公约</li>
              </ol>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 预约成功对话框 -->
      <el-dialog
        title="预约成功"
        :visible.sync="successDialogVisible"
        width="450px"
        :close-on-click-modal="false"
        :close-on-press-escape="false"
        :show-close="false"
        custom-class="success-dialog">
        <div class="success-dialog-content">
          <div class="success-icon-wrapper">
            <i class="el-icon-success success-icon"></i>
            <div class="success-icon-pulse"></div>
          </div>
          <p class="success-message">恭喜您，教室预约申请已提交成功！</p>
          <div class="success-info-card">
            <div class="info-row">
              <span class="info-label">预约编号</span>
              <span class="info-value">{{ reservationId }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">教室</span>
              <span class="info-value">{{ room.name || (room.buildingName + ' ' + room.roomName) }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">预约时间</span>
              <span class="info-value">{{ formatDate(reservationForm.startTime) }} - {{ formatTime(reservationForm.endTime) }}</span>
            </div>
            <div class="info-row">
              <span class="info-label">状态</span>
              <el-tag size="small" type="warning" effect="dark">待审核</el-tag>
            </div>
          </div>
          <p class="success-tips">您可以在"我的预约"中查看预约审核进度</p>
        </div>
        <span slot="footer" class="dialog-footer">
          <el-button type="info" @click="goToReservationList" icon="el-icon-menu">查看我的预约</el-button>
          <el-button type="primary" @click="continueReservation" icon="el-icon-plus">继续预约</el-button>
        </span>
      </el-dialog>
    </div>

    <!-- 页脚 -->
    <FooterBar />
  </div>
</template>

<script>
import TopNavbar from '@/views/front/components/TopNavbar.vue';
import { roomApi } from '@/api/room';
import { reservationApi } from '@/api/reservations';
import dayjs from 'dayjs';
import { roomTypeApi } from '@/api/roomType';
import FooterBar from '@/views/front/components/FooterBar.vue';

export default {
  name: 'CreateReservation',
  components: {
    TopNavbar,
    FooterBar
  },
  data() {

    // 自定义验证函数：结束时间必须晚于开始时间
    const validateEndTime = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请选择结束时间'));
      } else if (!this.reservationForm.startTime) {
        callback(new Error('请先选择开始时间'));
      } else if (dayjs(value).isBefore(dayjs(this.reservationForm.startTime))) {
        callback(new Error('结束时间必须晚于开始时间'));
      } else {
        callback();
      }
    };
    
    // 生成固定时间段数据
    const fixedTimeSlots = [
      // 上午
      { id: 'morning1', startTime: '08:20', endTime: '10:00', period: 'morning' },
      { id: 'morning2', startTime: '10:20', endTime: '12:00', period: 'morning' },
      // 下午
      { id: 'afternoon1', startTime: '14:00', endTime: '15:40', period: 'afternoon' },
      { id: 'afternoon2', startTime: '16:00', endTime: '17:40', period: 'afternoon' },
      // 晚上
      { id: 'evening1', startTime: '18:40', endTime: '20:20', period: 'evening' },
      { id: 'evening2', startTime: '20:30', endTime: '22:10', period: 'evening' }
    ];
    
    return {
      roomTypeList: [],
      // 加载状态
      loading: true,
      submitting: false,
      
      // 预约成功对话框
      successDialogVisible: false,
      reservationId: '',
      
      // 教室信息
      room: {},
      
      // 预约表单
      reservationForm: {
        roomId: '',
        title: '',
        startTime: '',
        endTime: '',
        purpose: '',
        attendees: 1,
        facilities: [],
        contactPhone: '',
        remarks: ''
      },
      
      // 表单验证规则
      reservationRules: {
        title: [
          { required: true, message: '请输入预约标题', trigger: 'blur' },
          { min: 2, max: 50, message: '标题长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        startTime: [
          { required: true, message: '请选择开始时间', trigger: 'change' }
        ],
        endTime: [
          { required: true, message: '请选择结束时间', trigger: 'change' },
          { validator: validateEndTime, trigger: 'change' }
        ],
        purpose: [
          { required: true, message: '请选择预约用途', trigger: 'change' }
        ],
        attendees: [
          { required: true, message: '请输入参与人数', trigger: 'blur' },
          { type: 'number', min: 1, message: '人数必须大于0', trigger: 'blur' }
        ],
        contactPhone: [
          { required: true, message: '请输入联系电话', trigger: 'blur' },
          { pattern: /^1[3-9]\d{9}$|^(0\d{2,3}-?)?[1-9]\d{6,7}(-\d{1,4})?$/, message: '请输入正确的电话号码', trigger: 'blur' }
        ]
      },
      
      // 时间段分类
      timePeriods: [
        { value: 'morning', label: '上午 (8:20-12:00)' },
        { value: 'afternoon', label: '下午 (14:00-17:40)' },
        { value: 'evening', label: '晚上 (18:40-22:10)' }
      ],
      
      // 固定时间段配置
      fixedTimeSlots: fixedTimeSlots,
      
      // 日期选择器
    selectedDate: dayjs().format('YYYY-MM-DD'),
    
    // 选中的时间段ID
    selectedTimeSlotId: null,
    
    // 可用设施选项
    availableFacilities: [
      { value: 'projector', label: '投影仪' },
      { value: 'computer', label: '电脑' },
      { value: 'microphone', label: '麦克风' }
    ],
    
    // 已被预约时间相关数据
    timeSlots: [],
    loadingTimeSlots: false,
    bookings: [],
    
    // 时间段分类
    timePeriods: [
      { value: 'morning', label: '上午 (8:20-12:00)' },
      { value: 'afternoon', label: '下午 (14:00-17:40)' },
      { value: 'evening', label: '晚上 (18:40-22:10)' }
    ]
    };
  },
  computed: {
    // 获取教室ID
    roomId() {
      // 优先使用路径参数，如果没有则使用查询参数
      return this.$route.params.roomId || this.$route.query.roomId;
    },
    
    // 可用时间段
    availableTimeSlots() {
      return this.generateAvailableTimeSlots();
    },
    
    // 格式化选中的日期
    formatSelectedDate() {
      let dateStr = this.selectedDate;
      if (typeof this.selectedDate === 'object' || (this.selectedDate && this.selectedDate.includes('T'))) {
        dateStr = dayjs(this.selectedDate).format('YYYY-MM-DD');
      }
      return dateStr;
    }
  },
  watch: {
    selectedTimeSlotId(newVal) {
      console.log('Watch selectedTimeSlotId:', newVal);
      if (newVal) {
        const slot = this.availableTimeSlots.find(s => s.id === newVal);
        if (slot) {
          this.reservationForm.startTime = slot.isoStart;
          this.reservationForm.endTime = slot.isoEnd;
        }
      }
    }
  },
  created() {

    this.fetchRoomTypeList()

    // 获取教室信息
    this.fetchRoomDetail();
    
    // 设置默认预约表单值
    this.initForm();

    // 如果从查询参数中获取了开始时间和结束时间，则设置到表单中
    if (this.$route.query.startTime && this.$route.query.endTime) {
      // 将字符串日期转换为日期对象，然后再格式化，修复日期选择器问题
      try {
        // 使用dayjs解析并格式化日期，确保格式正确
        const startTime = dayjs(this.$route.query.startTime).format('YYYY-MM-DD HH:mm:ss');
        const endTime = dayjs(this.$route.query.endTime).format('YYYY-MM-DD HH:mm:ss');
        
        console.log('解析的开始时间:', startTime);
        console.log('解析的结束时间:', endTime);
        
        this.reservationForm.startTime = startTime;
        this.reservationForm.endTime = endTime;
      } catch (error) {
        console.error('日期解析错误:', error);
        // 出错时使用默认时间
        this.initForm();
      }
    }
    
    // 获取可用时间
    this.fetchAvailableTime();
  },
  methods: {
    // 获取教室类型列表
    fetchRoomTypeList() {
      roomTypeApi.list().then(res => {
        this.roomTypeList = res.data.list
      })
    },
    /**
     * 获取教室详情
     */
    fetchRoomDetail() {
      this.loading = true;
      
      roomApi.getById(this.roomId)
        .then(response => {
          if (response && response.data) {
            this.room = response.data;
            console.log('获取到的教室详情:', this.room);
            
            // 确保设施是数组
            if (!Array.isArray(this.room.facilities)) {
              this.room.facilities = this.room.facilities ? this.room.facilities.split(',') : [];
            }
            
            // 更新可用设施选项
            this.updateAvailableFacilities();
          } else {
            this.$message.error('获取教室详情失败');
            // 使用模拟数据
            // this.loadMockRoomDetail();
          }
        })
        .catch(error => {
          console.error('获取教室详情出错', error);
          this.$message.error('获取教室详情出错');
          // 使用模拟数据
          this.loadMockRoomDetail();
        })
        .finally(() => {
          this.loading = false;
        });
    },
    
    /**
     * 加载模拟教室详情（测试用）
     */
    loadMockRoomDetail() {
      // 从路由查询参数中获取额外信息
      const roomName = this.$route.query.roomName;
      const roomTypeId = this.$route.query.roomTypeId;
      
      this.room = {
        id: this.roomId,
        buildingName: roomName ? roomName.split(' ')[0] || '主教学楼' : '主教学楼',
        roomName: roomName ? roomName.split(' ')[1] || '301' : '301',
        name: roomName || '主教学楼301',
        roomCode: `MJX-${roomName ? roomName.split(' ')[1] || '301' : '301'}`,
        floor: 3,
        roomTypeId: roomTypeId || 'classroom',
        type: roomTypeId || 'classroom',
        capacity: 60,
        openTime: '08:00-22:00',
        available: true,
        facilities: ['projector', 'computer', 'airConditioner', 'network'],
        description: '这是一间位于主教学楼3层的普通教室，适合小班教学、小组讨论等活动。教室配备基础投影设备和电脑，环境整洁舒适。'
      };
      
      // 更新可用设施选项
      this.updateAvailableFacilities();
      
      console.log('使用模拟数据:', this.room);
    },
    
    /**
     * 生成时间段列表
     * @param {Array} bookedSlots - 已预约的时间段
     * @returns {Array} - 所有时间段列表
     */
    generateTimeSlots(bookedSlots) {
      const slots = [];
      const date = this.formatSelectedDate; // 使用格式化后的日期
      const currentDate = dayjs(date); // 转换为dayjs对象以确保正确比较
      
      console.log('generateTimeSlots - 传入的已预约记录:', bookedSlots);
      console.log('generateTimeSlots - 当前选中日期:', date);
      
      // 为每个固定时间段创建完整的时间段对象
      this.fixedTimeSlots.forEach((fixedSlot, index) => {
        const slotStart = dayjs(`${date} ${fixedSlot.startTime}`);
        const slotEnd = dayjs(`${date} ${fixedSlot.endTime}`);
        
        console.log(`\n处理时间段 ${fixedSlot.startTime}-${fixedSlot.endTime}:`);
        console.log('时间段开始:', slotStart);
        console.log('时间段结束:', slotEnd);
        
        // 检查该时间段是否被预约
        const isBooked = bookedSlots.some(bookedSlot => {
          // 直接使用startTime和endTime字段，确保正确的日期比较
          const bookingStart = dayjs(bookedSlot.startTime);
          const bookingEnd = dayjs(bookedSlot.endTime);
          
          console.log(`\n与预约记录比较:`);
          console.log('预约开始:', bookingStart);
          console.log('预约结束:', bookingEnd);
          console.log('预约状态:', bookedSlot.status);
          
          // 确保只比较当前选中日期的预约记录
          const isSameDay = bookingStart.isSame(currentDate, 'day');
          console.log('是否同一天:', isSameDay);
          
          if (!isSameDay) {
            return false;
          }
          
          // 检查两个时间段是否有重叠
          const hasOverlap = !(slotEnd.isBefore(bookingStart) || slotStart.isAfter(bookingEnd));
          console.log('是否有重叠:', hasOverlap);
          
          return hasOverlap;
        });
        
        console.log(`\n时间段 ${fixedSlot.startTime}-${fixedSlot.endTime} 最终状态: ${isBooked ? '已预约' : '可用'}`);
        
        slots.push({
          id: `${slotStart.toISOString()}-${slotEnd.toISOString()}`,
          startTime: fixedSlot.startTime,
          endTime: fixedSlot.endTime,
          isoStart: slotStart.toISOString(),
          isoEnd: slotEnd.toISOString(),
          available: !isBooked,
          period: fixedSlot.period,
          // 如果被预约，添加冲突原因
          conflictReason: isBooked ? '该时间段已被预约' : ''
        });
      });
      
      console.log('\n最终生成的时间段:', slots);
      
      return slots;
    },
    
    /**
     * 获取可用时间
     */
    fetchAvailableTime() {
      this.loadingTimeSlots = true;
      
      // 确保日期格式正确 (YYYY-MM-DD)
      let formattedDate = this.selectedDate;
      if (typeof this.selectedDate === 'object' || this.selectedDate.includes('T')) {
        formattedDate = dayjs(this.selectedDate).format('YYYY-MM-DD');
      }
      
      const params = {
        roomId: this.roomId,
        date: formattedDate
      };
      
      console.log('请求可用时间参数:', params);
      
      reservationApi.getAvailability(params)
        .then(response => {
          if (response && response.data) {
            console.log('后端返回的预约数据:', response.data);
            // 生成时间段列表
            this.timeSlots = this.generateTimeSlots(response.data);
          } else {
            this.timeSlots = [];
          }
        })
        .catch(error => {
          console.error('获取可用时间出错', error);
          this.timeSlots = [];
        })
        .finally(() => {
          this.loadingTimeSlots = false;
        });
    },
    
    /**
     * 处理日期变化
     */
    handleDateChange() {
      // 重新获取可用时间
      this.fetchAvailableTime();
      
      // 日期变化时，重置时间段选择
      this.selectedTimeSlotId = null;
      this.reservationForm.startTime = '';
      this.reservationForm.endTime = '';
    },
    
    /**
     * 根据时间段分类获取时间段
     */
    getTimeSlotsByPeriod(period) {
      return this.timeSlots.filter(slot => slot.period === period);
    },
    
    /**
     * 更新可用设施选项
     */
    updateAvailableFacilities() {
      if (!this.room.facilities || this.room.facilities.length === 0) return;
      
      // 根据教室已有设施更新可选的设施
      this.availableFacilities = this.room.facilities.map(facility => {
        return {
          value: facility,
          label: this.formatFacility(facility)
        };
      });
    },
    
    /**
     * 日期禁用函数
     */
    disabledDate(time) {
      return time.getTime() < Date.now() - 8.64e7; // 不能选择过去的日期
    },
    
    /**
     * 生成可用时间段
     */
    generateAvailableTimeSlots() {
      const slots = [];
      const date = this.formatSelectedDate;
      const currentDate = dayjs(date);
      
      console.log('selectedDate:', date);
      console.log('当前时间:', dayjs().format('YYYY-MM-DD HH:mm:ss'));
      
      this.fixedTimeSlots.forEach((fixedSlot) => {
        const slotStart = dayjs(`${date} ${fixedSlot.startTime}`);
        const slotEnd = dayjs(`${date} ${fixedSlot.endTime}`);
        
        // 检查该时间段是否被预约
        const isBooked = this.timeSlots.some(existingSlot => {
          return existingSlot.startTime === fixedSlot.startTime && existingSlot.endTime === fixedSlot.endTime && !existingSlot.available;
        });
        
        slots.push({
          id: fixedSlot.id,
          startTime: fixedSlot.startTime,
          endTime: fixedSlot.endTime,
          isoStart: slotStart.format('YYYY-MM-DD HH:mm:ss'),
          isoEnd: slotEnd.format('YYYY-MM-DD HH:mm:ss'),
          available: !isBooked,
          period: fixedSlot.period,
          conflictReason: isBooked ? '该时间段已被预约' : ''
        });
      });
      
      return slots;
    },
    
    /**
     * 选择时间段
     */
    selectTimeSlot(slot) {
      if (slot.available) {
        this.reservationForm.startTime = slot.isoStart;
        this.reservationForm.endTime = slot.isoEnd;
      }
    },
    
    /**
     * 处理下拉框时间段变化
     */
    handleTimeSlotChange(slotId) {
      console.log('Selected slotId:', slotId);
      const slot = this.availableTimeSlots.find(s => s.id === slotId);
      if (slot) {
        this.reservationForm.startTime = slot.isoStart;
        this.reservationForm.endTime = slot.isoEnd;
      }
    },
    
    /**
     * 获取时间段标签
     */
    getPeriodLabel(period) {
      const periodObj = this.timePeriods.find(p => p.value === period);
      return periodObj ? periodObj.label : period;
    },
    
    /**
     * 初始化表单
     */
    initForm() {
      // 设置默认值
      this.reservationForm.roomId = this.roomId;
      
      // 获取用户电话
      const user = localStorage.getItem('user');
      if (user) {
        const userObj = JSON.parse(user);
        this.reservationForm.contactPhone = userObj.phone || '';
      }
    },

    /**
     * 提交预约
     */
    submitReservation() {
      this.$refs.reservationForm.validate(valid => {
        if (!valid) return;
        
        this.submitting = true;
        
        // 构造预约数据
        const reservationData = {
          ...this.reservationForm,
          facilities: this.reservationForm.facilities.join(','),
          userId: this.$store.state.user.id
        };
        
        console.log('提交预约数据:', reservationData);
        
        // 调用API创建预约
        reservationApi.createReservation(reservationData)
          .then(response => {
            if (response && response.code == 1) {
              console.log('预约成功:', response.data);
              this.reservationId = response.data.id || '临时ID-' + Math.floor(Math.random() * 10000);
              this.successDialogVisible = true;
              this.$message.success('预约申请提交成功！');
            } else {
              const errMsg = (response && response.msg) ? response.msg : '预约提交失败，请重试';
              this.$message.error(errMsg);
              console.error('预约失败响应:', response);
            }
          })
          .catch(error => {
            console.error('预约提交出错:', error);
            this.$message.error('网络异常，请稍后重试');
          })
          .finally(() => {
            this.submitting = false;
          });
      });
    },
    
    /**
     * 跳转到我的预约列表
     */
    goToReservationList() {
      this.successDialogVisible = false;
      this.$router.push('/my-reservations');
    },
    
    /**
     * 继续预约
     */
    continueReservation() {
      this.successDialogVisible = false;
      this.$router.push('/rooms');
    },
    
    /**
     * 格式化教室类型
     * @param {string} type - 教室类型
     * @returns {string} - 格式化后的教室类型
     */
    formatRoomType(roomTypeId) {
      const typeMap = this.roomTypeList.find(item => item.id == roomTypeId)
      return typeMap ? typeMap.typeName : '未知'
    },
    
    /**
     * 格式化设施
     * @param {string} facility - 设施
     * @returns {string} - 格式化后的设施
     */
    formatFacility(facility) {
      const facilityMap = {
        'projector': '投影仪',
        'computer': '电脑',
        'microphone': '麦克风',
        'experiment': '实验设备',
        'network': '网络',
        'airConditioner': '空调'
      };
      return facilityMap[facility] || facility;
    },
    
    /**
     * 获取设施图标
     * @param {string} facility - 设施
     * @returns {string} - 图标类名
     */
    getFacilityIcon(facility) {
      const iconMap = {
        'projector': 'el-icon-video-camera',
        'computer': 'el-icon-monitor',
        'microphone': 'el-icon-microphone',
        'experiment': 'el-icon-s-cooperation',
        'network': 'el-icon-connection',
        'airConditioner': 'el-icon-heavy-rain'
      };
      return iconMap[facility] || 'el-icon-s-tools';
    },
    
    /**
     * 计算预估费用
     * @returns {string} 格式化后的费用
     */
    calculateFee() {
      if (!this.reservationForm.startTime || !this.reservationForm.endTime) {
        return '0.00';
      }
      
      // 基本每小时费率，根据教室类型定义
      const hourlyRate = {
        'classroom': 50,
        'multimedia': 100,
        'lab': 150,
        'meeting': 80
      };
      
      // 获取教室类型
      const roomType = this.room.type || this.room.roomType || 'classroom';
      
      // 获取预约时长（小时）
      const startTime = dayjs(this.reservationForm.startTime);
      const endTime = dayjs(this.reservationForm.endTime);
      const hours = endTime.diff(startTime, 'hour', true);
      
      // 计算费用
      const rate = hourlyRate[roomType] || 50;
      const fee = rate * hours;
      
      // 返回格式化的费用
      return fee.toFixed(2);
    },
    
    /**
     * 格式化日期显示
     * @param {string} dateStr - 日期字符串
     * @returns {string} - 格式化后的日期
     */
    formatDate(dateStr) {
      if (!dateStr) return '';
      return dayjs(dateStr).format('YYYY-MM-DD HH:mm');
    },
    
    /**
     * 格式化时间显示
     * @param {string} dateStr - 日期字符串
     * @returns {string} - 格式化后的时间
     */
    formatTime(dateStr) {
      if (!dateStr) return '';
      return dayjs(dateStr).format('HH:mm');
    }
  }
};
</script>

<style scoped>
.create-reservation-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.content-wrapper {
  flex: 1;
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

.page-header {
  margin-bottom: 20px;
  background-color: white;
  padding: 15px 20px;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}

.page-title {
  margin-top: 15px;
  font-size: 24px;
  color: #303133;
  font-weight: 600;
  position: relative;
  padding-left: 12px;
}

.page-title:before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  height: 20px;
  width: 4px;
  background-color: #409EFF;
  border-radius: 2px;
}

.loading-container {
  padding: 20px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.reservation-form-card,
.room-info-card,
.notice-card,
.availability-card {
  margin-bottom: 20px;
  border-radius: 8px;
  animation: slideUp 0.5s ease-in-out;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-left {
  display: flex;
  align-items: center;
}

.header-left i {
  margin-right: 5px;
}

.submit-btn {
  width: 120px;
}

.room-info-content {
  padding: 10px 0;
}

.room-name {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.room-type {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #606266;
}

.room-type i {
  margin-right: 5px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.info-label {
  color: #909399;
}

.info-value {
  font-weight: bold;
}

.facilities-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.facilities-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.facility-tag {
  margin-bottom: 8px;
}

.facility-tag i {
  margin-right: 3px;
}

.notice-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
}

.notice-content ol {
  padding-left: 20px;
  margin: 0;
}

.notice-content li {
  margin-bottom: 8px;
}

.success-dialog {
  border-radius: 12px;
  overflow: hidden;
}

.success-dialog .el-dialog__header {
  background-color: #67C23A;
  color: white;
  padding: 15px 20px;
}

.success-dialog .el-dialog__title {
  color: white;
  font-weight: bold;
}

.success-icon-wrapper {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.success-icon {
  font-size: 80px;
  color: #67C23A;
  z-index: 2;
}

.success-icon-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background-color: rgba(103, 194, 58, 0.2);
  animation: pulse 1.5s infinite;
  z-index: 1;
}

@keyframes pulse {
  0% {
    transform: translate(-50%, -50%) scale(0.8);
    opacity: 0.8;
  }
  70% {
    transform: translate(-50%, -50%) scale(1.2);
    opacity: 0;
  }
  100% {
    transform: translate(-50%, -50%) scale(1.2);
    opacity: 0;
  }
}

.success-message {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 20px;
}

.success-info-card {
  background-color: #f8f8f8;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 20px;
  border-left: 4px solid #67C23A;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}

.info-row:last-child {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.info-label {
  color: #909399;
  font-size: 14px;
}

.success-tips {
  font-size: 14px;
  color: #909399;
  margin-top: 15px;
  text-align: center;
}

.dialog-footer {
  text-align: center;
  display: block;
  padding-top: 10px;
}

.dialog-footer .el-button {
  min-width: 140px;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 10px;
  }
  
  .reservation-form-card,
  .room-info-card,
  .notice-card,
  .availability-card {
    margin-bottom: 15px;
  }
}

.price {
  color: #F56C6C;
  font-size: 16px;
}

.room-description {
  margin-top: 15px;
  line-height: 1.6;
}

.room-description p {
  color: #606266;
}

/* 已被预约时间模块样式 */
.date-selector {
  margin-bottom: 20px;
}

.time-slots-loading {
  padding: 10px;
}

.time-slots-summary {
  display: flex;
  justify-content: space-around;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  margin-bottom: 15px;
}

.summary-item {
  text-align: center;
  padding: 0 15px;
}

.summary-label {
  font-size: 14px;
  color: #606266;
  margin-right: 5px;
}

.summary-value {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
}

.summary-item.available .summary-value {
  color: #67C23A;
}

.summary-item.booked .summary-value {
  color: #F56C6C;
}

.time-slot-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
}

.time-slot-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 15px;
  border-radius: 4px;
  border: 1px solid #EBEEF5;
  margin-bottom: 10px;
  transition: all 0.3s ease;
}

.time-slot-item.available {
  background-color: #F0F9EB;
  border-color: #E1F3D8;
}

.time-slot-item.unavailable {
  background-color: #FEF0F0;
  border-color: #FDE2E2;
}

.time-range {
  font-size: 14px;
  font-weight: 500;
}

.time-slot-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.warning-icon {
  color: #E6A23C;
  font-size: 16px;
  cursor: pointer;
}

@media (max-width: 768px) {
  .time-slot-grid {
    grid-template-columns: 1fr;
  }
}

.facility-checkbox-group {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.facility-checkbox-group .el-checkbox {
  margin-right: 15px;
  margin-bottom: 10px;
}

.form-buttons {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.form-buttons .el-button {
  min-width: 120px;
  transition: all 0.3s;
}

.form-buttons .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.submit-btn {
  width: 150px;
  margin-right: 15px;
}

.reservation-form-card {
  background: linear-gradient(to bottom, #ffffff, #f9fafc);
}

.el-form-item {
  margin-bottom: 20px;
}

/* 时间段选择样式 */
.time-slot-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
  margin-top: 10px;
}

.time-slot-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #dcdfe6;
}

.time-slot-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.time-slot-card.selected {
  border-color: #409eff;
  background-color: #ecf5ff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.time-slot-card .el-card__body {
  padding: 15px;
  text-align: center;
}

.time-slot-time {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #303133;
}

.time-slot-period {
  font-size: 12px;
  color: #909399;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .time-slot-container {
    grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  }
}
</style>