<template>
  <!-- 总容器 -->
  <div class="wrapper">
    <!-- 顶部导航栏：左侧返回箭头（$router.go(-1) 回套餐页），中间标题"选择体检日期"，右侧占位 -->
    <header>
      <i class="fa fa-angle-left" @click="$router.go(-1)"></i>
      <p>选择体检日期</p>
      <div></div>
    </header>
    <!-- 顶部占位条：防止内容被固定定位的 header 遮挡 -->
    <div class="top-ban"></div>

    <!-- 自绘日历区（页面主体）：不使用第三方日历组件，用 table+ul 手写月历 -->
    <section>
      <!-- 年月切换栏：左右箭头调用 changeMonth(-1/+1) 切换上/下个月，中间显示当前年月 -->
      <div class="date-box">
        <i class="fa fa-angle-left" @click="changeMonth(-1)"></i>
        <p>{{ year }}年{{ month }}月</p>
        <i class="fa fa-angle-right" @click="changeMonth(1)"></i>
      </div>
      <!-- 星期表头：周日到周六，v-for 遍历 data.weeks 渲染 -->
      <table>
        <tr>
          <th v-for="w in weeks" :key="w">{{ w }}</th>
        </tr>
      </table>
      <!-- 日期网格：
           先用 firstDayOffset 渲染若干空 li 占位（本月 1 号前面补空格，对齐星期），
           再 v-for 渲染 1~days 号；每个日期下方 v-if 判断后端有数据时显示余量文字，
           日期数字的 class：fontcolor=可选（正常色）、pselect=已被选中，点击触发 selectDay -->
      <ul>
        <li v-for="n in firstDayOffset" :key="'blank' + n"></li>
        <li v-for="day in days" :key="day">
          <p
            :class="{
              fontcolor: !isDisabled(day),
              pselect: selectedDay === day
            }"
            @click="selectDay(day)"
          >{{ day }}</p>
          <p v-if="getNum(day) !== null">{{ numText(day) }}</p>
        </li>
      </ul>
    </section>

    <!-- 底部操作条：右侧"下一步"按钮，点击调用 next 校验并跳确认订单页 -->
    <div class="bottom-btn">
      <div></div>
      <div @click="next">下一步</div>
    </div>
  </div>
</template>

<script>
// 导入统一的 axios 请求实例（baseURL 指向后端 http://localhost:8080）
import request from '../common'
// 导入轻量 toast 提示工具
import { toast } from '../utils/toast'

export default {
  // 组件名：SelectDate 选择体检日期页（路由 /selectDate），
  // 是预约流程第 4 步：按医院+月份拉取"每天可预约余量"日历，选中日期后进入确认订单
  name: 'SelectDate',
  data() {
    return {
      // hpId：医院 id，从套餐页路由参数 this.$route.query.hpId 取得，查日历和跳下一页都要用
      hpId: this.$route.query.hpId,
      // smId：套餐 id，从套餐页路由参数 this.$route.query.smId 取得，继续传给确认订单页
      smId: this.$route.query.smId,
      // mode：预约方式（0=本人 1=家属），从路由参数取得，parseInt 转数字，继续向下传递
      mode: parseInt(this.$route.query.mode || 0),
      // weeks：星期表头文字数组（日 一 二 三 四 五 六），固定写死
      weeks: ['日', '一', '二', '三', '四', '五', '六'],
      // year：当前展示的年份，初始为系统当前年
      year: new Date().getFullYear(),
      // month：当前展示的月份（1~12，getMonth() 返回 0~11 所以 +1），初始为系统当前月
      month: new Date().getMonth() + 1,
      // days：本月一共有多少天（buildGrid 里按年月重新计算，初始占位 30）
      days: 30,
      // firstDayOffset：本月 1 号前面要补的空白格数量（= 1 号是星期几，周日为 0）
      firstDayOffset: 0,
      // calendarList：后端日历数据数组，每个元素含 day（几号）和 appointmentNum（当天剩余可预约数），
      // 来自接口 POST /calendar/listAppointmentCalendar
      calendarList: [],
      // selectedDay：当前选中的日期（几号），0 表示还没选
      selectedDay: 0
    }
  },
  // mounted：组件挂载完成后调用 loadCalendar()，按当前年月从后端加载可预约日历
  mounted() {
    // 组件挂载完成后立即按"当前年月"从后端加载可预约日历
    this.loadCalendar()
  },
  methods: {
    // loadCalendar：从后端拉取指定医院指定年月的预约日历
    // 调用接口 POST /calendar/listAppointmentCalendar，
    // 参数 { hpId 医院id, year 年, month 月 }；
    // 返回数据存入 calendarList（每个元素：day=几号，appointmentNum=当天剩余预约名额），
    // 然后调用 buildGrid() 计算本月天数和起始偏移，完成日历网格渲染
    loadCalendar() {
      // 调后端日历接口 POST /calendar/listAppointmentCalendar：
      // 参数 hpId（医院 id，parseInt 转数字）、year、month（当前展示的年月）
      request
        .post('/calendar/listAppointmentCalendar', {
          hpId: parseInt(this.hpId),
          year: this.year,
          month: this.month
        })
        .then((res) => {
          // 把返回的日历数组存入 calendarList（每元素含 day=几号、appointmentNum=当天剩余名额）
          this.calendarList = res.data
          // 日历数据就绪后计算本月天数与起始偏移，完成网格渲染
          this.buildGrid()
        })
    },
    // buildGrid：计算日历网格的两个关键值——
    // 1. days：new Date(年, 月, 0).getDate() 是"取上月的第 0 天=本月最后一天"的小技巧，得到本月总天数；
    // 2. firstDayOffset：new Date(年, 月-1, 1).getDay() 得到本月 1 号是星期几（0=周日），
    //    用于在网格前补对应数量的空白格，让 1 号对准正确的星期列
    buildGrid() {
      // 技巧：new Date(年, 月, 0) 的"第 0 天"即上月最后一天 = 本月总天数，getDate() 取出
      this.days = new Date(this.year, this.month, 0).getDate()
      // new Date(年, 月-1, 1).getDay() 得到本月 1 号是星期几（0=周日），用于网格前补空白格
      this.firstDayOffset = new Date(this.year, this.month - 1, 1).getDay()
    },
    // getNum：查某一天的剩余可预约数——
    // 在 calendarList 里找 day 等于该号的记录，找到返回其 appointmentNum，
    // 找不到（后端没配这天）返回 null；模板里据此决定是否显示余量文字
    getNum(day) {
      // 在日历数组里找 day 等于该号的记录
      const item = this.calendarList.find((c) => c.day === day)
      // 找到就返回该天剩余可预约数 appointmentNum；找不到（后端没配这天）返回 null
      return item ? item.appointmentNum : null
    },
    // numText：把余量数字转成展示文字——余量 > 0 显示"余N"，等于 0 显示"约满"，无数据显示空串
    numText(day) {
      // 先复用 getNum 拿到当天余量数字
      const num = this.getNum(day)
      // 无数据（null）返回空串，模板里 v-if 据此不渲染余量文字
      if (num === null) {
        return ''
      }
      // 有数据：余量 > 0 显示"余N"，等于 0 显示"约满"
      return num > 0 ? '余' + num : '约满'
    },
    // isPast：判断某天是否已经过去——把(年,月,日)拼成 0 点时刻与"今天 0 点"比较，
    // 早于今天 0 点就是过去的日子
    isPast(day) {
      // 拿到当前系统时间
      const today = new Date()
      // 把(展示年, 展示月, 该日)拼成 Date 对象（month 要 -1 因为 getMonth 从 0 计数）
      const date = new Date(this.year, this.month - 1, day)
      // 把"今天"也截成 0 点整，保证两边都是同精度比较
      const todayZero = new Date(today.getFullYear(), today.getMonth(), today.getDate())
      // 该天 0 点早于今天 0 点 → 是过去的日子，返回 true
      return date.getTime() < todayZero.getTime()
    },
    // isDisabled：判断某天是否不可选（置灰）——三种情况满足其一即禁用：
    // 1. isPast 过去的日子；2. getNum 返回 null（后端没配置该天）；3. 余量 appointmentNum <= 0（已约满）
    isDisabled(day) {
      // 先查该天剩余可预约数（可能是 null）
      const num = this.getNum(day)
      // 三种情况任一成立即禁用：过去的日子 / 后端没配置该天 / 余量<=0（约满）
      return this.isPast(day) || num === null || num <= 0
    },
    // selectDay：点击某天——若该天被禁用（isDisabled）则直接忽略，
    // 否则记录到 selectedDay（模板里用 pselect 高亮选中样式）
    selectDay(day) {
      // 该天是禁用状态（过去/约满/未配置）就直接忽略这次点击
      if (this.isDisabled(day)) {
        return
      }
      // 可选日期：记录到 selectedDay，模板里用 pselect 样式高亮选中
      this.selectedDay = day
    },
    // changeMonth：切换上/下个月——step 为 -1 上个月、1 下个月；
    // 月份跨年时自动进位/退位（12 月再往后=次年 1 月，1 月再往前=去年 12 月）；
    // 切换后清空已选日期 selectedDay=0，并重新调 loadCalendar 拉取新月份的余量日历
    changeMonth(step) {
      // 在当前月份基础上加 step（-1=上个月，1=下个月）
      let month = this.month + step
      // 年份先默认不变，跨年时再调整
      let year = this.year
      // 月份超过 12：进位到次年 1 月
      if (month > 12) {
        month = 1
        year++
      }
      // 月份小于 1：退位到去年 12 月
      if (month < 1) {
        month = 12
        year--
      }
      // 把新的年月写回 data，页面标题"X年X月"随之更新
      this.year = year
      this.month = month
      // 换月后之前选中的日期已不属于本月，清空选中状态
      this.selectedDay = 0
      // 重新按新年月向后端拉取该月的余量日历
      this.loadCalendar()
    },
    // next：点击"下一步"——
    // 1. 未选日期先 toast 提示"请选择体检日期"并中断；
    // 2. 把(年,月,日)拼成 "yyyy-MM-dd" 格式字符串（padStart 补零保证两位）；
    // 3. 跳转确认订单页 /confirmOrder，query 带四个参数：hpId 医院 id、smId 套餐 id、
    //    date 体检日期字符串、mode 预约方式（0=本人 1=家属）
    next() {
      // 校验：还没选日期（selectedDay 为 0）就 toast 提示并中断
      if (!this.selectedDay) {
        toast('请选择体检日期')
        return
      }
      // 把(年,月,日)拼成 "yyyy-MM-dd" 字符串；padStart(2,'0') 给月/日补零保证两位（如 03）
      const date = `${this.year}-${String(this.month).padStart(2, '0')}-${String(this.selectedDay).padStart(2, '0')}`
      // 跳转确认订单页 /confirmOrder，query 携带 hpId 医院 id、smId 套餐 id、
      // date 体检日期字符串、mode 预约方式（0=本人 1=家属）
      this.$router.push({
        path: '/confirmOrder',
        query: { hpId: this.hpId, smId: this.smId, date: date, mode: this.mode }
      })
    }
  }
}
</script>

<!-- 本页样式：引入评审框架的 selectdate.css；font-awesome 与 reset.css 已在 main.js 全局引入 -->
<style scoped>
    @import url("../assets/prj/css/selectdate.css");
</style>
