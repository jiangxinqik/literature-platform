<template>
  <div class="dashboard-container">
    <h2 class="page-title">📊 数据统计仪表盘</h2>

    <!-- 顶部统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="12" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon blue">👤</div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.totalUsers || 0 }}</div>
            <div class="stat-label">总用户数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon green">📝</div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.totalArticles || 0 }}</div>
            <div class="stat-label">总作品数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon orange">💬</div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.totalComments || 0 }}</div>
            <div class="stat-label">总评论数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="12" :sm="12" :md="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-icon purple">👁️</div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.totalViews || 0 }}</div>
            <div class="stat-label">总浏览量</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 今日数据 + 作品状态 -->
    <el-row :gutter="20">
      <el-col :xs="24" :sm="24" :md="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <span>📅 今日数据</span>
          </template>
          <div class="today-data">
            <div class="today-item">
              <span class="today-label">今日新增用户</span>
              <span class="today-value">{{ stats.todayUsers || 0 }}</span>
            </div>
            <div class="today-item">
              <span class="today-label">今日新增作品</span>
              <span class="today-value">{{ stats.todayArticles || 0 }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="12">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <span>📊 作品状态分布</span>
          </template>
          <div class="status-list">
            <div v-for="(count, label) in stats.articleStatusCount" :key="label" class="status-item">
              <span class="status-label">{{ label }}</span>
              <el-progress
                :percentage="getPercentage(count, totalArticles)"
                :color="getStatusColor(label)"
                :stroke-width="10"
              />
              <span class="status-count">{{ count }}</span>
            </div>
            <div v-if="Object.keys(stats.articleStatusCount || {}).length === 0" class="empty-tip">
              暂无数据
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 近7天趋势 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <span>📈 近7天作品发布趋势</span>
          </template>
          <div ref="chartRef" style="width:100%;height:300px;"></div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 分类分布 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="chart-card" shadow="hover">
          <template #header>
            <span>🏷️ 分类作品分布</span>
          </template>
          <div ref="pieChartRef" style="width:100%;height:300px;"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, reactive, onMounted, nextTick, watch } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getDashboardData } from '@/api/dashboard'

export default {
  name: 'AdminDashboard',
  setup() {
    const loading = ref(false)
    const stats = ref({
      totalUsers: 0,
      totalArticles: 0,
      totalComments: 0,
      totalViews: 0,
      todayUsers: 0,
      todayArticles: 0,
      articleStatusCount: {},
      dateLabels: [],
      articleTrend: [],
      categoryStats: []
    })

    const chartRef = ref(null)
    const pieChartRef = ref(null)
    let chartInstance = null
    let pieChartInstance = null

    const totalArticles = ref(0)

    const getPercentage = (count, total) => {
      if (!total || total === 0) return 0
      return Math.round((count / total) * 100)
    }

    // 状态色：同为暖色系，但饱和度和明度拉开，进度条一眼能分清
    const getStatusColor = (label) => {
      const map = {
        '草稿': '#8a7563',
        '已发布': '#5f9e4f',
        '审核中': '#e0a83c',
        '已撤回': '#cf5a4a',
        '待编辑': '#cf5a4a'
      }
      return map[label] || '#b06a2c'
    }

    // 图表色板：秋日大地色鲜亮版。
    // 旧的一套（#8b6b4f/#7a6552/#9b7b9e…）明度和饱和度都挤在一起，饼图扇区相互糊成一片，
    // 因此在保持暖色系的前提下拉开色相与明度：橙 → 黄 → 橄榄绿 → 砖红 → 紫藤 → 松石青 → 玫红 → 深棕
    const CHART_COLORS = ['#d9773f', '#e3ab3d', '#88a04b', '#b03b32', '#7b63b0', '#3b8b8e', '#c9566e', '#8a6242']

    const getCategoryColor = (name) => {
      let hash = 0
      for (let i = 0; i < name.length; i++) {
        hash = name.charCodeAt(i) + ((hash << 5) - hash)
      }
      return CHART_COLORS[Math.abs(hash) % CHART_COLORS.length]
    }

    // 图表通用文字/线色
    const AXIS_TEXT = '#4a3626'
    const AXIS_LINE = '#ddcab1'
    const SPLIT_LINE = '#e8dbc6'

    // 渲染趋势图
    const renderChart = () => {
      if (!chartRef.value) return
      if (!chartInstance) {
        chartInstance = echarts.init(chartRef.value)
      }

      const dateLabels = stats.value.dateLabels || []
      const articleTrend = stats.value.articleTrend || []

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: function(params) {
            const p = params[0]
            return `${p.name}<br/>发布作品：${p.value} 篇`
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '10%',
          top: '5%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: dateLabels,
          axisLine: { lineStyle: { color: AXIS_LINE } },
          axisTick: { lineStyle: { color: AXIS_LINE } },
          axisLabel: { color: AXIS_TEXT, fontSize: 12 }
        },
        yAxis: {
          type: 'value',
          minInterval: 1,
          axisLine: { show: true, lineStyle: { color: AXIS_LINE } },
          splitLine: { lineStyle: { color: SPLIT_LINE, type: 'dashed' } },
          axisLabel: { color: AXIS_TEXT, fontSize: 12 }
        },
        series: [
          {
            name: '发布作品',
            type: 'bar',
            data: articleTrend,
            itemStyle: {
              // 焦糖橙→浅杏，比原来的棕→米提高一档亮度，柱子在米纸上立得住
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#d9773f' },
                { offset: 1, color: '#f3c98f' }
              ]),
              borderRadius: [5, 5, 0, 0],
              borderColor: '#c9682f',
              borderWidth: 1
            },
            barWidth: '45%',
            label: {
              show: true,
              position: 'top',
              color: '#8f4c18',
              fontSize: 12,
              fontWeight: 600,
              formatter: (params) => params.value === 0 ? '' : params.value
            }
          }
        ]
      }

      chartInstance.setOption(option)
      chartInstance.resize()
    }

    // 渲染分类饼图
    const renderPieChart = () => {
      if (!pieChartRef.value) return
      if (!pieChartInstance) {
        pieChartInstance = echarts.init(pieChartRef.value)
      }

      const categoryStats = stats.value.categoryStats || []

      const sum = categoryStats.reduce((s, i) => s + (i.count || 0), 0)
      // 占比 < 5% 的扇区不挂标签，否则几个小分类的标签会挤成一团、引线互相穿插；
      // 这些小扇区靠右侧图例识别即可
      const data = categoryStats.map(item => ({
        name: item.name,
        value: item.count,
        label: { show: sum > 0 ? (item.count || 0) / sum >= 0.05 : true }
      }))

      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} 篇 ({d}%)'
        },
        legend: {
          orient: 'vertical',
          right: '16%',
          top: 'center',
          textStyle: { color: AXIS_TEXT, fontSize: 13 },
          itemWidth: 14,
          itemHeight: 10,
          itemGap: 10
        },
        series: [
          {
            type: 'pie',
            radius: ['44%', '76%'],
            center: ['32%', '52%'],
            avoidLabelOverlap: true,
            itemStyle: {
              borderRadius: 8,
              borderColor: '#fffdf9',
              borderWidth: 3
            },
            label: {
              show: true,
              formatter: '{b}\n{d}%',
              color: AXIS_TEXT,
              fontSize: 12,
              fontWeight: 500
            },
            labelLine: {
              length: 14,
              length2: 10,
              lineStyle: { color: AXIS_LINE, width: 1.2 }
            },
            emphasis: {
              scaleSize: 8,
              label: {
                show: true,
                fontSize: 14,
                fontWeight: 'bold',
                color: '#2c1810'
              }
            },
            data: data.length > 0 ? data : [{ name: '暂无数据', value: 1 }],
            color: CHART_COLORS
          }
        ]
      }

      pieChartInstance.setOption(option)
      pieChartInstance.resize()
    }

    const fetchData = async () => {
      loading.value = true
      try {
        const res = await getDashboardData()
        console.log('仪表盘数据:', res)
        const data = res || {}
        stats.value = {
          totalUsers: data.totalUsers || 0,
          totalArticles: data.totalArticles || 0,
          totalComments: data.totalComments || 0,
          totalViews: data.totalViews || 0,
          todayUsers: data.todayUsers || 0,
          todayArticles: data.todayArticles || 0,
          articleStatusCount: data.articleStatusCount || {},
          dateLabels: data.dateLabels || [],
          articleTrend: data.articleTrend || [],
          categoryStats: data.categoryStats || []
        }
        totalArticles.value = stats.value.totalArticles || 1

        await nextTick()
        renderChart()
        renderPieChart()
      } catch (error) {
        console.error('获取仪表盘数据失败:', error)
        ElMessage.error('获取数据失败')
      } finally {
        loading.value = false
      }
    }

    // 窗口变化自适应
    const handleResize = () => {
      if (chartInstance) chartInstance.resize()
      if (pieChartInstance) pieChartInstance.resize()
    }

    onMounted(() => {
      fetchData()
      window.addEventListener('resize', handleResize)
    })

    return {
      loading,
      stats,
      totalArticles,
      chartRef,
      pieChartRef,
      getPercentage,
      getStatusColor,
      getCategoryColor,
      fetchData
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background: #f2e9db;
  min-height: calc(100vh - 120px);
}

.page-title {
  margin: 0 0 20px 0;
  color: #2c1810;
  font-size: 22px;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 16px 20px;
  border-radius: 12px;
  border: none;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  width: 100%;
  padding: 0;
}

.stat-icon {
  font-size: 40px;
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}

.stat-icon.blue {
  background: #fbe8d6;
}
.stat-icon.green {
  background: #eaf3e0;
}
.stat-icon.orange {
  background: #fbe9d4;
}
.stat-icon.purple {
  background: #f1e8f4;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #2c1810;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #7a6552;
  margin-top: 4px;
}

.chart-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: none;
}

.chart-card :deep(.el-card__header) {
  font-weight: 600;
  color: #2c1810;
  border-bottom: 1px solid #ece0cf;
}

.today-data {
  display: flex;
  gap: 40px;
  padding: 10px 0;
}

.today-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.today-label {
  font-size: 14px;
  color: #7a6552;
}

.today-value {
  font-size: 32px;
  font-weight: 700;
  color: #b06a2c;
  margin-top: 4px;
}

.status-list,
.category-list {
  padding: 4px 0;
}

.status-item,
.category-item {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 14px;
}

.status-item:last-child,
.category-item:last-child {
  margin-bottom: 0;
}

.status-label,
.category-name {
  font-size: 14px;
  color: #4a3626;
  min-width: 56px;
}

.status-item .el-progress,
.category-item .el-progress {
  flex: 1;
}

/* 进度条轨道：原来的浅米几乎与页面底同色，2% 的小占比完全看不出长度 */
.status-item :deep(.el-progress-bar__outer) {
  background-color: #ecdbc3;
}

/* 进度条里的百分比文字（部分状态会显示） */
.status-item :deep(.el-progress__text) {
  color: #4a3626;
  font-size: 13px;
}

.status-count,
.category-count {
  font-size: 14px;
  font-weight: 600;
  color: #2c1810;
  min-width: 30px;
  text-align: right;
}

.empty-tip {
  text-align: center;
  color: #7a6552;
  padding: 20px 0;
}
</style>