<template>
  <div class="room-detail-container">
    <!-- 顶部导航栏 -->
    <top-navbar></top-navbar>
    
    <div class="content-wrapper">
      <div class="page-header">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item :to="{ path: '/rooms' }">教室预约</el-breadcrumb-item>
          <el-breadcrumb-item>教室详情</el-breadcrumb-item>
        </el-breadcrumb>
        <h2 class="page-title">教室详情</h2>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-container">
        <el-skeleton :rows="10" animated />
      </div>
      
      <!-- 教室信息卡片 -->
      <el-row v-else :gutter="20">
        <el-col :xs="24" :sm="24" :md="16">
          <el-card class="room-info-card" shadow="hover">
            <div slot="header" class="card-header">
              <div class="header-left">
                <el-tag :type="room.status == '1' ? 'success' : 'danger'" class="room-status">
                  {{ room.status == '1' ? '可预约' : '不可预约' }}
                </el-tag>
                <h3 class="room-title">{{ room.buildingName }} {{ room.roomName }}</h3>
              </div>
              <div class="header-right">
                <el-button 
                  type="primary" 
                  size="small" 
                  @click="bookRoom" 
                  :disabled="!room.status == '1'"
                  icon="el-icon-date">
                  立即预约
                </el-button>
              </div>
            </div>
            
            <div class="room-detail-content">
              <div class="detail-section">
                <h4 class="section-title"><i class="el-icon-info"></i> 基本信息</h4>
                <el-row :gutter="20" class="info-row">
                  <el-col :span="8" class="info-item">
                    <span class="info-label">教室编号</span>
                    <span class="info-value">{{ room.roomCode || '暂无' }}</span>
                  </el-col>
                  <el-col :span="8" class="info-item">
                    <span class="info-label">所在楼层</span>
                    <span class="info-value">{{ room.floor || '暂无' }}层</span>
                  </el-col>
                  <el-col :span="8" class="info-item">
                    <span class="info-label">教室类型</span>
                    <span class="info-value">{{ formatRoomType(room.roomType) }}</span>
                  </el-col>
                  <el-col :span="8" class="info-item">
                    <span class="info-label">容纳人数</span>
                    <span class="info-value">{{ room.capacity || 0 }}人</span>
                  </el-col>
                  <el-col :span="8" class="info-item">
                    <span class="info-label">开放时间</span>
                    <span class="info-value">{{ room.openTime || '08:00-22:00' }}</span>
                  </el-col>
                  <el-col :span="8" class="info-item">
                    <span class="info-label">使用状态</span>
                    <span class="info-value" :class="room.status == '1' ? 'text-success' : 'text-danger'">
                      {{ room.status == '1' ? '可用' : '不可用' }}
                    </span>
                  </el-col>
                </el-row>
              </div>
              
              <div class="detail-section">
                <h4 class="section-title"><i class="el-icon-collection"></i> 设施信息</h4>
                <div class="facilities-list">
                  <el-tag 
                    v-for="(facility, index) in room.facilities" 
                    :key="index"
                    class="facility-tag"
                    effect="plain"
                    type="info">
                    <i :class="getFacilityIcon(facility)"></i> {{ formatFacility(facility) }}
                  </el-tag>
                  <el-empty v-if="!room.facilities || room.facilities.length === 0" description="暂无设施信息" :image-size="100"></el-empty>
                </div>
              </div>
              
              <div class="detail-section">
                <h4 class="section-title"><i class="el-icon-document"></i> 教室描述</h4>
                <div class="room-description">
                  {{ room.description || '暂无教室描述信息' }}
                </div>
              </div>
              
              <div class="detail-section">
                <h4 class="section-title"><i class="el-icon-warning"></i> 使用须知</h4>
                <div class="room-usage-notes">
                  <ol>
                    <li>预约成功后请按时使用，如需取消请提前操作</li>
                    <li>请爱护教室设施，保持教室卫生</li>
                    <li>使用结束后请关闭电源、门窗</li>
                    <li>禁止在教室内吸烟、用火</li>
                    <li>如设备使用有问题，请联系管理员</li>
                  </ol>
                </div>
              </div>
            </div>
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
            
            <div class="booking-btn-container">
              <el-button 
                type="primary" 
                @click="bookRoom" 
                :disabled="!room.available"
                icon="el-icon-date"
                class="booking-btn">
                立即预约
              </el-button>
            </div>
          </el-card>
          
          <!-- 预约记录卡片 -->
          <el-card class="booking-records-card" shadow="hover">
            <div slot="header" class="card-header">
              <i class="el-icon-s-order"></i> {{ formatSelectedDate }} 预约记录
            </div>
            
            <div v-if="loadingBookings" class="bookings-loading">
              <el-skeleton :rows="3" animated />
            </div>
            
            <div v-else-if="!bookings || bookings.length === 0" class="no-bookings">
              <el-empty description="今日暂无预约记录" :image-size="100"></el-empty>
            </div>
            
            <el-timeline v-else>
              <el-timeline-item
                v-for="booking in bookings"
                :key="booking.id"
                :timestamp="booking.startTime + ' - ' + booking.endTime"
                :type="getBookingType(booking.status)"
                :color="getBookingColor(booking.status)"
                size="large">
                <el-card shadow="hover" class="booking-card">
                  <div class="booking-info">
                    <div class="booking-title">{{ booking.title || '预约使用' }}</div>
                    <el-tag size="mini" :type="getBookingTagType(booking.status)">
                      {{ formatBookingStatus(booking.status) }}
                    </el-tag>
                  </div>
                  <div class="booking-user">预约人: {{ booking.userName || '匿名用户' }}</div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 页脚 -->
    <FooterBar />
  </div>
</template>

<script>
import TopNavbar from '@/views/front/components/TopNavbar.vue';
import FooterBar from '@/views/front/components/FooterBar.vue';
import { roomApi } from '@/api/room';
import { reservationApi } from '@/api/reservations';
import dayjs from 'dayjs';

export default {
  name: 'RoomDetail',
  components: {
    TopNavbar,
    FooterBar
  },
  data() {
    return {
      // 加载状态
      loading: true,
      loadingTimeSlots: false,
      loadingBookings: false,
      
      // 教室信息
      room: {},
      
      // 选中的日期
      selectedDate: dayjs().format('YYYY-MM-DD'),
      
      // 时间段
      timeSlots: [],
      
      // 预约记录
      bookings: [],
      
      // 时间段分类
      timePeriods: [
        { value: 'morning', label: '上午 (8:20-12:00)' },
        { value: 'afternoon', label: '下午 (14:00-17:40)' },
        { value: 'evening', label: '晚上 (18:40-22:10)' }
      ],
      
      // 固定时间段配置
      fixedTimeSlots: [
        // 上午
        { startTime: '08:20', endTime: '10:00', period: 'morning' },
        { startTime: '10:20', endTime: '12:00', period: 'morning' },
        // 下午
        { startTime: '14:00', endTime: '15:40', period: 'afternoon' },
        { startTime: '16:00', endTime: '17:40', period: 'afternoon' },
        // 晚上
        { startTime: '18:40', endTime: '20:20', period: 'evening' },
        { startTime: '20:30', endTime: '22:10', period: 'evening' }
      ]
    };
  },
  computed: {
    // 获取教室ID
    roomId() {
      return this.$route.params.id;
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
  created() {
    // 初始化日期为今天
    this.selectedDate = dayjs().format('YYYY-MM-DD');
    
    // 获取教室详情
    this.fetchRoomDetail();
    
    // 获取可用时间
    this.fetchAvailableTime();
    
    // 获取今日预约记录
    this.fetchBookingRecords();
  },
  methods: {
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
          } else {
            this.$message.error('获取教室详情失败');
            // 使用模拟数据
            this.loadMockRoomDetail();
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
            
            console.log('获取到的时间段:', this.timeSlots);
            
            // 额外的调试信息
            console.log('当前选择的日期:', this.formatSelectedDate);
            console.log('当前选择的日期(dayjs对象):', dayjs(this.formatSelectedDate));
            // 检查第一个预约记录的时间
            if (response.data && response.data.length > 0) {
              const firstBooking = response.data[0];
              console.log('第一个预约记录的开始时间:', firstBooking.startTime);
              console.log('第一个预约记录的结束时间:', firstBooking.endTime);
              console.log('第一个预约记录的开始时间(dayjs对象):', dayjs(firstBooking.startTime));
              console.log('第一个预约记录的状态:', firstBooking.status);
              
              // 手动检查时间段重叠
              const testSlot = this.fixedTimeSlots[1]; // 10:20-12:00的时间段
              const testSlotStart = dayjs(`${this.formatSelectedDate} ${testSlot.startTime}`);
              const testSlotEnd = dayjs(`${this.formatSelectedDate} ${testSlot.endTime}`);
              const bookingStart = dayjs(firstBooking.startTime);
              const bookingEnd = dayjs(firstBooking.endTime);
              
              console.log('测试时间段:', testSlot);
              console.log('测试时间段开始:', testSlotStart);
              console.log('测试时间段结束:', testSlotEnd);
              console.log('时间段是否重叠:', !(testSlotEnd.isBefore(bookingStart) || testSlotStart.isAfter(bookingEnd)));
              console.log('是否是同一天:', bookingStart.isSame(dayjs(this.formatSelectedDate), 'day'));
            }
          } else {
            this.timeSlots = [];
            this.loadMockTimeSlots();
          }
        })
        .catch(error => {
          console.error('获取可用时间出错', error);
          this.timeSlots = [];
          this.loadMockTimeSlots();
        })
        .finally(() => {
          this.loadingTimeSlots = false;
        });
    },
    
    /**
     * 获取今日预约记录
     */
    fetchBookingRecords() {
      this.loadingBookings = true;
      
      // 确保使用正确的日期格式
      let formattedDate = this.selectedDate;
      if (typeof this.selectedDate === 'object' || (this.selectedDate && this.selectedDate.includes('T'))) {
        formattedDate = dayjs(this.selectedDate).format('YYYY-MM-DD');
      }
      
      const params = {
        roomId: this.roomId,
        startDate: formattedDate
      };
      
      console.log('请求预约记录参数:', params);
      
      reservationApi.getReservationList(params)
        .then(response => {
          if (response && response.data) {
            this.bookings = response.data.rows || [];
            console.log('获取到的预约记录:', this.bookings);
          } else {
            this.bookings = [];
            // 使用模拟数据
            this.loadMockBookings();
          }
        })
        .catch(error => {
          console.error('获取预约记录出错', error);
          this.bookings = [];
          // 使用模拟数据
          this.loadMockBookings();
        })
        .finally(() => {
          this.loadingBookings = false;
        });
    },
    
    /**
     * 加载模拟教室详情（测试用）
     */
    loadMockRoomDetail() {
      this.room = {
        id: this.roomId,
        buildingName: '主教学楼',
        roomName: '301',
        roomCode: 'MJX-301',
        floor: 3,
        roomType: 'classroom',
        capacity: 60,
        openTime: '08:00-22:00',
        available: true,
        facilities: ['projector', 'computer', 'airConditioner', 'network'],
        description: '这是一间位于主教学楼3层的普通教室，适合小班教学、小组讨论等活动。教室配备基础投影设备和电脑，环境整洁舒适。'
      };
    },
    
    /**
     * 加载模拟可用时间（测试用）
     */
    loadMockTimeSlots() {
      this.timeSlots = [
        { id: 1, startTime: '08:20', endTime: '10:00', available: true, period: 'morning' },
        { id: 2, startTime: '10:20', endTime: '12:00', available: false, period: 'morning' },
        { id: 3, startTime: '14:00', endTime: '15:40', available: true, period: 'afternoon' },
        { id: 4, startTime: '16:00', endTime: '17:40', available: true, period: 'afternoon' },
        { id: 5, startTime: '18:40', endTime: '20:20', available: false, period: 'evening' },
        { id: 6, startTime: '20:30', endTime: '22:10', available: true, period: 'evening' }
      ];
    },
    
    /**
     * 加载模拟预约记录（测试用）
     */
    loadMockBookings() {
      this.bookings = [
        { 
          id: 1, 
          title: '高数课程辅导', 
          startTime: '10:00', 
          endTime: '12:00', 
          status: 'approved', 
          userName: '张教授' 
        },
        { 
          id: 2, 
          title: '学习小组讨论', 
          startTime: '18:00', 
          endTime: '20:00', 
          status: 'completed', 
          userName: '李同学' 
        }
      ];
    },
    
    /**
     * 按时间段分类获取时间槽
     * @param {string} period - 时间段
     * @returns {Array} - 时间槽数组
     */
    getTimeSlotsByPeriod(period) {
      return this.timeSlots.filter(slot => slot.period === period);
    },
    
    /**
     * 格式化教室类型
     * @param {string} type - 教室类型
     * @returns {string} - 格式化后的教室类型
     */
    formatRoomType(type) {
      // 处理可能的中文类型名称直接返回
      if (type && typeof type === 'string' && 
          (type.includes('教室') || type.includes('实验室') || type.includes('会议室'))) {
        return type;
      }
      
      const typeMap = {
        'classroom': '普通教室',
        'multimedia': '多媒体教室',
        'lab': '实验室',
        'meeting': '会议室',
      };
      return typeMap[type] || type;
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
     * 禁用日期
     * @param {Date} date - 日期
     * @returns {boolean} - 是否禁用
     */
    disabledDate(date) {
      return date < new Date(new Date().setHours(0, 0, 0, 0));
    },
    
    /**
     * 获取预约状态类型
     * @param {string} status - 预约状态
     * @returns {string} - 状态类型
     */
    getBookingType(status) {
      const typeMap = {
        'pending': 'warning',
        'approved': 'primary',
        'completed': 'success',
        'cancelled': 'info'
      };
      return typeMap[status] || 'primary';
    },
    
    /**
     * 获取预约状态颜色
     * @param {string} status - 预约状态
     * @returns {string} - 状态颜色
     */
    getBookingColor(status) {
      const colorMap = {
        'pending': '#E6A23C',
        'approved': '#409EFF',
        'completed': '#67C23A',
        'cancelled': '#909399'
      };
      return colorMap[status] || '#409EFF';
    },
    
    /**
     * 获取预约标签类型
     * @param {string} status - 预约状态
     * @returns {string} - 标签类型
     */
    getBookingTagType(status) {
      const typeMap = {
        'pending': 'warning',
        'approved': 'primary',
        'completed': 'success',
        'cancelled': 'info'
      };
      return typeMap[status] || 'primary';
    },
    
    /**
     * 格式化预约状态
     * @param {string} status - 预约状态
     * @returns {string} - 格式化后的状态
     */
    formatBookingStatus(status) {
      const statusMap = {
        'pending': '待确认',
        'approved': '已确认',
        'completed': '已完成',
        'cancelled': '已取消'
      };
      return statusMap[status] || status;
    },
    
    /**
     * 预约教室
     */
    bookRoom() {
      // 检查用户是否登录
      const token = localStorage.getItem('token');
      if (!token) {
        this.$message({
          message: '请先登录后再进行预约',
          type: 'warning'
        });
        this.$router.push('/login');
        return;
      }
      
      // 跳转到预约页面
      this.$router.push(`/reservations/create/${this.roomId}`);
    },
    
    /**
     * 根据时间判断属于哪个时间段
     * @param {string} isoTime - ISO格式时间
     * @returns {string} - 时间段
     */
    getTimePeriod(isoTime) {
      const hour = dayjs(isoTime).hour();
      const minute = dayjs(isoTime).minute();
      const totalMinutes = hour * 60 + minute;
      
      // 上午：8:20 - 12:00 (500 - 720分钟)
      if (totalMinutes >= 500 && totalMinutes < 720) {
        return 'morning';
      } 
      // 下午：14:00 - 17:40 (840 - 1060分钟)
      else if (totalMinutes >= 840 && totalMinutes < 1060) {
        return 'afternoon';
      } 
      // 晚上：18:40 - 22:10 (1120 - 1330分钟)
      else if (totalMinutes >= 1120 && totalMinutes < 1330) {
        return 'evening';
      }
      return '';
    },
    
    /**
     * 处理日期变化
     */
    handleDateChange() {
      // 更新可用时间
      this.fetchAvailableTime();
      // 同时更新预约记录
      this.fetchBookingRecords();
    }
  }
};
</script>

<style scoped>
.room-detail-container {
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

.room-info-card,
.availability-card,
.booking-records-card {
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

.room-status {
  margin-right: 10px;
}

.room-title {
  margin: 0;
  font-size: 18px;
}

.room-detail-content {
  padding: 10px 0;
}

.detail-section {
  margin-bottom: 20px;
}

.section-title {
  font-size: 16px;
  color: #303133;
  margin-bottom: 15px;
  font-weight: 600;
  display: flex;
  align-items: center;
}

.section-title i {
  margin-right: 5px;
  color: #409EFF;
}

.info-row {
  margin-bottom: 15px;
}

.info-item {
  margin-bottom: 15px;
  display: flex;
  flex-direction: column;
}

.info-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 5px;
}

.info-value {
  font-size: 16px;
  color: #303133;
}

.text-success {
  color: #67C23A;
}

.text-danger {
  color: #F56C6C;
}

.facilities-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.facility-tag {
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  padding: 8px 12px;
}

.facility-tag i {
  margin-right: 5px;
}

.room-description,
.room-usage-notes {
  font-size: 14px;
  line-height: 1.6;
  color: #606266;
}

.room-usage-notes ol {
  padding-left: 20px;
  margin: 0;
}

.room-usage-notes li {
  margin-bottom: 8px;
}

.date-selector {
  margin-bottom: 20px;
}

.time-slots-loading,
.bookings-loading {
  padding: 10px;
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

.booking-btn-container {
  margin-top: 20px;
  text-align: center;
}

.booking-btn {
  width: 100%;
}

.booking-card {
  margin-bottom: 10px;
}

.booking-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 5px;
}

.booking-title {
  font-weight: bold;
}

.booking-user {
  font-size: 13px;
  color: #909399;
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 10px;
  }
  
  .room-info-card,
  .availability-card,
  .booking-records-card {
    margin-bottom: 15px;
  }
  
  .time-slot-grid {
    grid-template-columns: 1fr;
  }
  
  .info-item {
    margin-bottom: 10px;
  }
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
</style> 