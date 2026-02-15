<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <top-navbar></top-navbar>
    
    <!-- 顶部轮播图 -->
    <el-carousel height="300px" indicator-position="outside" class="main-carousel">
      <el-carousel-item v-for="(item, index) in carouselItems" :key="index">
        <div class="carousel-content" :style="{ backgroundImage: `url(${item.image})` }">
          <div class="carousel-overlay">
            <h2 class="carousel-title">{{ item.title }}</h2>
            <p class="carousel-desc">{{ item.description }}</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <el-container class="main-content">
      <el-main>
        <el-row :gutter="20">
          <!-- 左侧内容：公告和快速预约 -->
          <el-col :span="16">


            <!-- 公告卡片 -->
            <el-card class="card-item" shadow="hover">
              <div slot="header" class="card-header">
                <span><i class="el-icon-bell"></i> 最新公告</span>
                <router-link to="/announcements" class="card-more">
                  查看更多 <i class="el-icon-arrow-right"></i>
                </router-link>
              </div>
              
              <div v-if="loading" class="loading-placeholder">
                <el-skeleton :rows="3" animated></el-skeleton>
              </div>
              <div v-else>
                <el-timeline>
                  <el-timeline-item
                    v-for="item in announcements"
                    :key="item.id"
                    :timestamp="formatTime(item.startTime)"
                    placement="top"
                    :type="getTimelineItemType(item.id)"
                  >
                    <el-card class="announcement-card" shadow="hover">
                      <h3 class="announcement-title">
                        <router-link :to="`/announcements/detail/${item.id}`">{{ item.title }}</router-link>
                      </h3>
                      <p class="announcement-content">{{ item.content.substring(0, 100) }}{{ item.content.length > 100 ? '...' : '' }}</p>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
              </div>
            </el-card>
          </el-col>

          <!-- 右侧内容：教室统计和热门教室 -->
          <el-col :span="8">
            <!-- 教室使用情况卡片 -->
            <el-card class="card-item" shadow="hover">
              <div slot="header" class="card-header">
                <span><i class="el-icon-pie-chart"></i> 教室使用情况</span>
              </div>
              
              <div ref="usageChart" class="chart-container"></div>
              
              <div class="room-stats">
                <div class="room-stat-item">
                  <div class="room-stat-header">
                    <span class="room-type"><i class="el-icon-school"></i> 普通教室</span>
                    <span class="room-value">{{ roomStats.classroom || 75 }}% 空闲</span>
                  </div>
                  <el-progress :percentage="roomStats.classroom || 75" :color="'#67C23A'" :stroke-width="15"></el-progress>
                </div>
                
                <div class="room-stat-item">
                  <div class="room-stat-header">
                    <span class="room-type"><i class="el-icon-monitor"></i> 多媒体教室</span>
                    <span class="room-value">{{ roomStats.multimedia || 45 }}% 空闲</span>
                  </div>
                  <el-progress :percentage="roomStats.multimedia || 45" :color="'#E6A23C'" :stroke-width="15"></el-progress>
                </div>
                
                <div class="room-stat-item">
                  <div class="room-stat-header">
                    <span class="room-type"><i class="el-icon-cpu"></i> 实验室</span>
                    <span class="room-value">{{ roomStats.lab || 60 }}% 空闲</span>
                  </div>
                  <el-progress :percentage="roomStats.lab || 60" :color="'#409EFF'" :stroke-width="15"></el-progress>
                </div>
              </div>
            </el-card>

            <!-- 热门教室卡片 -->
            <el-card class="card-item" shadow="hover">
              <div slot="header" class="card-header">
                <span><i class="el-icon-star-on"></i> 今日热门教室</span>
              </div>
              
              <div v-if="loading" class="loading-placeholder">
                <el-skeleton :rows="5" animated></el-skeleton>
              </div>
              <div v-else>
                <el-collapse v-model="activeNames" accordion>
                  <el-collapse-item
                    v-for="(room, index) in hotRooms"
                    :key="room.roomId"
                    :title="(index + 1) + '. ' + room.roomName"
                    :name="room.roomId"
                  >
                    <div class="hot-room-content">
                      <div class="hot-room-info">
                        <span>
                          <i class="el-icon-office-building"></i>
                          {{ room.buildingName }}
                        </span>
                        <el-tag size="small" type="danger">预约次数: {{ room.reservationCount }}</el-tag>
                      </div>
                      <el-button type="primary" size="mini" plain class="hot-room-btn" @click="handleQuickReserveRoom(room.roomId, room.roomName)">
                        <i class="el-icon-notebook-2"></i> 立即预约
                      </el-button>
                    </div>
                  </el-collapse-item>
                </el-collapse>
                <div v-if="!hotRooms || hotRooms.length === 0" class="empty-data">
                  <i class="el-icon-information"></i>
                  <p>暂无热门教室数据</p>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>

    <!-- 快速访问区域 -->
    <!-- <div class="quick-access-section">
      <div class="container">
        <h2 class="section-title">快速访问</h2>
        <div class="quick-access-grid">
          <div class="quick-access-card" @click="$router.push('/help')">
            <div class="card-icon">
              <i class="el-icon-question"></i>
            </div>
            <h3>帮助中心</h3>
            <p>查看系统使用指南、预约规则、常见问题解答</p>
            <el-button type="text" class="learn-more">
              了解更多 <i class="el-icon-arrow-right"></i>
            </el-button>
          </div>
          
          <div class="quick-access-card" @click="$router.push('/about')">
            <div class="card-icon">
              <i class="el-icon-info"></i>
            </div>
            <h3>关于我们</h3>
            <p>了解系统开发背景、团队信息和版本历史</p>
            <el-button type="text" class="learn-more">
              了解更多 <i class="el-icon-arrow-right"></i>
            </el-button>
          </div>
          
          <div class="quick-access-card" @click="$router.push('/feedback')">
            <div class="card-icon">
              <i class="el-icon-chat-dot-square"></i>
            </div>
            <h3>意见反馈</h3>
            <p>提交系统使用过程中的问题或改进建议</p>
            <el-button type="text" class="learn-more">
              了解更多 <i class="el-icon-arrow-right"></i>
            </el-button>
          </div>
        </div>
      </div>
    </div> -->



    <!-- 页脚 -->
    <FooterBar />
  </div>
</template>

<script>
import TopNavbar from '@/views/front/components/TopNavbar'
import AnnouncementCard from '@/views/front/announcements/components/AnnouncementCard'
import * as echarts from 'echarts/lib/echarts'
import 'echarts/lib/chart/pie'
import 'echarts/lib/component/tooltip'
import 'echarts/lib/component/title'
import 'echarts/lib/component/legend'
import announcementApi from '@/api/announcement'
import { roomTypeApi } from '@/api/roomType'
import { statisticsApi } from '@/api/statistics'
import { roomApi } from '@/api/room'
import FooterBar from '@/views/front/components/FooterBar'
import dayjs from 'dayjs'

export default {
  name: 'Home',
  components: {
    TopNavbar,
    AnnouncementCard,
    FooterBar
  },
  data() {
    
    return {
      roomTypeList: [],
      // 轮播图数据
      carouselItems: [
        {
          title: '欢迎使用教室预约系统',
          description: '轻松预约、高效管理，为您的学习和教学保驾护航',
          image: 'https://picsum.photos/id/180/1000/300'
        },
        {
          title: '全新多媒体教室',
          description: '图书馆新楼3楼301-305多媒体教室现已开放预约，欢迎使用',
          image: 'https://picsum.photos/id/513/1000/300'
        },
        {
          title: '期末考试教室安排',
          description: '6月20日至7月10日期间，部分教室将暂停预约',
          image: 'https://picsum.photos/id/429/1000/300'
        }
      ],
      
      // 加载状态
      loading: false,
      reservationLoading: false,
      

      
      // 教室使用情况数据
      roomStats: {
        classroom: 0,
        multimedia: 0,
        lab: 0
      },
      
      // 时间范围参数
      params: {
        start: dayjs().format('YYYY-MM-DD'),
        end: dayjs().format('YYYY-MM-DD')
      },
      
      // 教室使用率数据
      roomUtilizationRate: 0,
      
      // 热门教室数据
      hotRooms: [],
      
      // 公告数据
      announcements: [
        {
          id: 1,
          title: '关于期末考试期间教室预约的通知',
          content: '为保障期末考试顺利进行，6月20日至7月10日期间，部分教室将暂停预约，请广大师生理解和支持。具体暂停预约的教室包括：主教学楼101-110、201-210、301-310，科技楼201-204，请相关人员提前安排教室使用。',
          createTime: '2023-06-15T10:30:00'
        },
        {
          id: 2,
          title: '教室预约系统维护通知',
          content: '系统将于本周六凌晨2:00-4:00进行例行维护，期间可能无法访问，请广大用户提前安排使用时间，由此带来的不便敬请谅解。',
          createTime: '2023-06-10T09:15:00'
        },
        {
          id: 3,
          title: '新增多媒体教室开放通知',
          content: '图书馆新楼3楼301-305多媒体教室现已开放预约，欢迎使用。这些教室配备了最新的投影设备、智能黑板和音响系统，特别适合举办讲座、研讨会和小型会议等活动。',
          createTime: '2023-06-01T14:20:00'
        }
      ],
      
      // 折叠面板激活项
      activeNames: [1],
      
      // 图表实例
      chart: null
    }
  },
  mounted() {
    this.initChart()
    this.fetchData()
  },
  created() {
    this.getAnnouncements()
    this.fetchRoomTypeList()
    this.fetchRoomUtilizationRate()

    //今日热门教室
    this.fetchTodayHotRooms()
  },
  beforeDestroy() {
    if (this.chart) {
      this.chart.dispose()
      this.chart = null
    }
    window.removeEventListener('resize', this.resizeChart)
  },
  computed: {

  },
  methods: {
    //今日热门教室
    fetchTodayHotRooms() {
      this.loading = true;
      roomApi.getTodayHotRooms().then(res => {
        if (res.code === 1 && res.data) {
          this.hotRooms = res.data;
        } else {
          this.hotRooms = [];
        }
        this.loading = false;
      }).catch(error => {
        console.error('获取热门教室失败:', error);
        this.hotRooms = [];
        this.loading = false;
        this.$message.error('获取热门教室数据失败');
      });
    },
    // 获取教室类型列表
    fetchRoomTypeList() {
      roomTypeApi.list().then(res => {
        if (res && res.data && res.data.list) {
          this.roomTypeList = res.data.list;
        } else {
          this.roomTypeList = [];
          console.warn('获取教室类型列表失败或返回数据格式不正确');
        }
      }).catch(error => {
        console.error('获取教室类型列表异常:', error);
        this.roomTypeList = [];
      });
    },
    // 获取公告数据
    getAnnouncements() {
      const params = {
        status: 1
      }

      announcementApi.getAnnouncements(params)
        .then(response => {
          if (response && response.data && response.data.rows) {
            this.announcements = response.data.rows;
          } else {
            this.announcements = [];
            console.warn('获取公告数据失败或返回数据格式不正确');
          }
        })
        .catch(error => {
          console.error('获取公告数据异常:', error);
          this.announcements = [];
        });
    },

    // 获取数据
    fetchData() {
      this.loading = true
      
      // 模拟API调用
      setTimeout(() => {
        this.loading = false
      }, 1000)
    },
    
    // 获取教室使用率数据
    fetchRoomUtilizationRate() {
      // 获取概览数据：教室使用率
      statisticsApi.getClassroomUsageRate(this.params)
        .then(response => {
          if (response && response.code === 1) {
            this.roomUtilizationRate = (response.data * 100).toFixed(1);
            
            // 更新图表数据
            if (this.chart) {
              this.updateUsageChart(this.roomUtilizationRate);
            }
          }
        });
        
      // 获取教室类型使用分布
      statisticsApi.getClassroomDistribution(this.params)
        .then(response => {
          if (response && response.code === 1) {
            const res = response.data;
            if (res && res.length > 0) {
              // 遍历教室类型，更新使用率
              res.forEach(item => {
                if (item.typeName.includes('普通')) {
                  this.roomStats.classroom = (100 - item.usageRate * 100).toFixed(1);
                } else if (item.typeName.includes('多媒体')) {
                  this.roomStats.multimedia = (100 - item.usageRate * 100).toFixed(1);
                } else if (item.typeName.includes('实验')) {
                  this.roomStats.lab = (100 - item.usageRate * 100).toFixed(1);
                }
              });
            }
          }
        });
    },
    
    // 更新教室使用率图表
    updateUsageChart(usageRate) {
      const freeRate = 100 - usageRate;
      const option = {
        series: [
          {
            data: [
              { value: usageRate, name: '已占用', itemStyle: { color: '#F56C6C' } },
              { value: freeRate, name: '空闲', itemStyle: { color: '#67C23A' } }
            ]
          }
        ]
      };
      this.chart.setOption(option);
    },
    
    // 初始化图表
    initChart() {
      this.chart = echarts.init(this.$refs.usageChart)
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'horizontal',
          left: 'center',
          bottom: 'bottom',
          data: ['已占用', '空闲']
        },
        series: [
          {
            name: '教室使用情况',
            type: 'pie',
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '18',
                fontWeight: 'bold'
              }
            },
            data: [
              { value: this.roomUtilizationRate || 35, name: '已占用', itemStyle: { color: '#F56C6C' } },
              { value: 100 - (this.roomUtilizationRate || 35), name: '空闲', itemStyle: { color: '#67C23A' } }
            ]
          }
        ]
      }
      
      this.chart.setOption(option)
      window.addEventListener('resize', this.resizeChart)
    },
    
    // 调整图表大小
    resizeChart() {
      if (this.chart) {
        this.chart.resize()
      }
    },
    

    
    // 获取时间线项目类型
    getTimelineItemType(id) {
      const types = ['primary', 'success', 'warning', 'danger'];
      return types[id % types.length];
    },
    
    // 格式化教室类型
    formatRoomType(roomTypeId) {
      const typeMap = this.roomTypeList.find(item => item.id == roomTypeId)
      return typeMap ? typeMap.typeName : '未知'
    },
    
    // 获取教室类型图标
    getRoomTypeIcon(type) {
      const iconMap = {
        'classroom': 'el-icon-school',
        'multimedia': 'el-icon-monitor',
        'lab': 'el-icon-cpu',
        'meeting': 'el-icon-office-building'
      }
      return iconMap[type] || 'el-icon-room'
    },
    
    // 格式化时间
    formatTime(dateStr) {
      if (!dateStr) return '-'
      
      const date = new Date(dateStr)
      const now = new Date()
      const diff = now - date
      
      // 一小时内
      if (diff < 3600000) {
        return Math.floor(diff / 60000) + '分钟前'
      }
      
      // 一天内
      if (diff < 86400000) {
        return Math.floor(diff / 3600000) + '小时前'
      }
      
      // 一周内
      if (diff < 604800000) {
        return Math.floor(diff / 86400000) + '天前'
      }
      
      // 超过一周
      return date.toLocaleDateString()
    },
    
    // 格式化日期时间为字符串
    formatDateTime(date) {
      if (!date) return ''
      
      const d = new Date(date)
      const year = d.getFullYear()
      const month = String(d.getMonth() + 1).padStart(2, '0')
      const day = String(d.getDate()).padStart(2, '0')
      const hours = String(d.getHours()).padStart(2, '0')
      const minutes = String(d.getMinutes()).padStart(2, '0')
      
      return `${year}-${month}-${day} ${hours}:${minutes}`
    },
    
    // 获取教室类型标签类型
    getRoomTypeTagType(type) {
      const typeMap = {
        'classroom': 'info',
        'multimedia': 'success',
        'lab': 'warning',
        'meeting': 'danger'
      };
      return typeMap[type] || 'info';
    },
    
    // 快速预约指定教室
    handleQuickReserveRoom(roomId, roomName) {
      // 检查用户是否登录
      const token = localStorage.getItem('token');
      if (!token) {
        this.$confirm('您尚未登录，是否前往登录页面?', '提示', {
          confirmButtonText: '前往登录',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$router.push('/login');
        }).catch(() => {});
        return;
      }
      
      // 跳转到预约创建页面
      this.$router.push({
        path: '/reservation/create',
        query: {
          roomId: roomId,
          roomName: roomName
        }
      });
    },
  }
}
</script>

<style scoped>
.home-container {
  background-color: #f5f7fa;
  min-height: 100vh;
}

/* 轮播图样式 */
.main-carousel {
  margin-bottom: 20px;
}

.carousel-content {
  height: 100%;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.carousel-overlay {
  background-color: rgba(0, 0, 0, 0.5);
  color: #fff;
  padding: 30px;
  border-radius: 8px;
  text-align: center;
  max-width: 80%;
}

.carousel-title {
  font-size: 24px;
  margin-bottom: 15px;
}

.carousel-desc {
  font-size: 16px;
  margin: 0;
}

/* 主体内容区域 */
.main-content {
  padding: 0 20px 30px;
}

.card-item {
  margin-bottom: 20px;
  transition: all 0.3s ease;
  border-radius: 8px;
  overflow: hidden;
}

.card-item:hover {
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
  transform: translateY(-5px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: bold;
}

.card-header i {
  margin-right: 8px;
  font-size: 18px;
}

.card-more {
  font-size: 14px;
  color: #409EFF;
  font-weight: normal;
}

/* 图表容器 */
.chart-container {
  height: 250px;
  margin-bottom: 15px;
}

/* 预约按钮 */
.action-button {
  width: 100%;
}

/* 教室统计 */
.room-stats {
  margin-top: 15px;
}

.room-stat-item {
  margin-bottom: 15px;
}

.room-stat-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}

.room-type {
  font-size: 14px;
}

.room-type i {
  margin-right: 5px;
}

.room-value {
  font-weight: bold;
  font-size: 14px;
}

/* 公告样式 */
.announcement-card {
  margin-bottom: 10px;
}

.announcement-title {
  font-size: 16px;
  margin: 0 0 10px 0;
}

.announcement-title a {
  color: #303133;
  text-decoration: none;
}

.announcement-title a:hover {
  color: #409EFF;
}

.announcement-content {
  font-size: 14px;
  color: #606266;
  margin: 0;
  line-height: 1.5;
}

/* 热门教室 */
.hot-room-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.hot-room-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.loading-placeholder {
  padding: 10px;
}

/* Element UI 样式覆盖 */
:deep(.el-timeline-item__timestamp) {
  color: #909399;
  font-size: 12px;
}

:deep(.el-collapse-item__header) {
  font-size: 14px;
  font-weight: bold;
}

:deep(.el-collapse-item__content) {
  padding: 10px;
}

/* 快速预约表单相关样式 */
.form-button-container {
  margin-bottom: 0;
  margin-top: 10px;
  text-align: center;
}

.quick-reserve-btn {
  padding: 10px 30px;
  font-size: 14px;
}

@media (max-width: 768px) {
  .el-form-item {
    margin-bottom: 15px;
  }
}

/* 可用教室弹窗相关样式 */
.available-rooms-dialog .el-dialog__header {
  background-color: #409EFF;
  padding: 15px 20px;
  border-radius: 8px 8px 0 0;
}

.available-rooms-dialog .el-dialog__title {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
}

.available-rooms-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #fff;
}

.available-rooms-dialog .el-dialog__body {
  padding: 20px;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 5px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.selected-time, .room-type {
  display: flex;
  align-items: center;
}

.time-label, .type-label {
  font-weight: 500;
  margin-right: 8px;
  color: #606266;
}

.time-value {
  font-weight: 600;
  color: #303133;
}

.room-table {
  border-radius: 5px;
  overflow: hidden;
}

.room-table .el-table__header-wrapper th {
  background-color: #f2f6fc;
  color: #606266;
  font-weight: 600;
}

.dialog-footer {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

/* 动画效果 */
.available-rooms-dialog .el-table__body tr {
  transition: all 0.3s;
}

.available-rooms-dialog .el-table__body tr:hover {
  background-color: #f0f9ff !important;
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.available-rooms-dialog .el-button {
  transition: all 0.3s;
}

.available-rooms-dialog .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 快速访问区域样式 */
.quick-access-section {
  background-color: #f5f7fa;
  padding: 40px 0;
  margin-top: 20px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 15px;
}

.section-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 30px;
  text-align: center;
  position: relative;
  color: #303133;
}

.section-title:after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 50px;
  height: 3px;
  background-color: #409EFF;
}

.quick-access-grid {
  display: flex;
  justify-content: center;
  gap: 30px;
  flex-wrap: wrap;
}

.quick-access-card {
  background-color: #fff;
  padding: 30px 20px;
  border-radius: 8px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 280px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.05);
}

.quick-access-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.card-icon {
  font-size: 48px;
  margin-bottom: 20px;
  color: #409EFF;
  background-color: #ecf5ff;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.quick-access-card h3 {
  font-size: 18px;
  margin-bottom: 15px;
  color: #303133;
}

.quick-access-card p {
  color: #606266;
  margin-bottom: 20px;
  line-height: 1.6;
  height: 60px;
}

.learn-more {
  color: #409EFF;
  font-size: 14px;
  font-weight: bold;
}

@media (max-width: 768px) {
  .quick-access-grid {
    flex-direction: column;
    align-items: center;
  }
  
  .quick-access-card {
    width: 100%;
    max-width: 350px;
  }
}

.empty-data {
  text-align: center;
  padding: 30px 0;
  color: #909399;
}

.empty-data i {
  font-size: 40px;
  margin-bottom: 10px;
}

.empty-data p {
  font-size: 14px;
}
</style> 