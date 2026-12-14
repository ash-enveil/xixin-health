<template>
  <div class="page">
    <!-- 头栏 -->
    <!-- 顶部头栏：左侧系统 Logo + 名称，右侧显示当前登录医生的真实姓名
         （doctor 来自 data，登录时已从 sessionStorage 中还原） -->
    <div class="header">
      <div class="header-title">
        <span class="neusoft">Neusoft</span>
        <span class="sys-name">东软体检报告管理系统</span>
      </div>
      <!-- {{ }} 插值表达式：把 data 中的数据显示到页面 -->
      <div class="header-right">医生: {{ doctor.realName }}</div>
    </div>

    <div class="main">
      <!-- 左侧预约客户信息面板 -->
      <!-- 左侧面板：显示当前订单（订单页跳转时通过 ?orderId=xxx 带过来）对应的体检客户信息，
           数据来自 data.orders —— loadOrders() 从后端查回的订单详情（含关联的 users/setmeal） -->
      <div class="info-panel">
        <div class="panel-title">预约客户信息</div>
        <!-- 信息表：每行是"标签+值"两列结构，值用插值表达式从 orders 对象取；
             关联对象(users/setmeal)可能不存在，三元判断取不到时显示 '-'，避免页面报错 -->
        <div class="info-table">
          <div class="info-row"><span class="label">预约编号</span><span class="value">{{ orders.orderId }}</span></div>
          <!-- 手机号码即用户编号 userId -->
          <div class="info-row"><span class="label">手机号码</span><span class="value">{{ orders.userId }}</span></div>
          <div class="info-row"><span class="label">真实姓名</span><span class="value">{{ orders.users ? orders.users.realName : '-' }}</span></div>
          <!-- 性别存的是数字(1男/0女)，调 formatSex 转成中文显示 -->
          <div class="info-row"><span class="label">性别</span><span class="value">{{ formatSex(orders.users ? orders.users.sex : null) }}</span></div>
          <div class="info-row"><span class="label">套餐类型</span><span class="value">{{ orders.setmeal ? orders.setmeal.name : '-' }}</span></div>
          <div class="info-row"><span class="label">体检日期</span><span class="value">{{ orders.orderDate }}</span></div>
        </div>
        <!-- "查询体检用户"按钮：点击重新调 loadOrders()，刷新左侧客户信息 -->
        <el-button type="primary" size="small" class="query-btn" @click="loadOrders">查询体检用户</el-button>
      </div>

      <!-- 右侧报告编辑区 -->
      <!-- 右侧报告编辑区：上半部分是"各检查项报告"（血常规、尿常规等，每项一个可折叠区块），
           下半部分是"总检结论"（医生填写的最终结论项，支持增改删与归档） -->
      <div class="edit-panel">
        <!-- 各检查项报告(可折叠) -->
        <!-- v-for 遍历 ciReportList 渲染多个折叠区块（每个元素是一项检查，如"血常规"）；
             :key 绑定每项唯一 id(cirId) 帮助 Vue 高效更新列表；
             每个区块对象 = 检查项名 ciName + 明细数组 ciDetailedReportList + 折叠状态 expanded -->
        <div class="ci-block" v-for="ciReport in ciReportList" :key="ciReport.cirId">
          <!-- 区块标题栏：点击调 toggleBlock(ciReport) 实现折叠/展开；
               右侧小箭头用 :class 动态绑定：未展开(expanded=false)时追加 collapsed 类，
               让箭头旋转 -90 度指示折叠状态 -->
          <div class="block-header" @click="toggleBlock(ciReport)">
            <span class="ci-name">{{ ciReport.ciName }}</span>
            <i class="fa fa-angle-down arrow" :class="{ collapsed: !ciReport.expanded }"></i>
          </div>
          <!-- 区块内容：v-show 控制显隐。
               ★技术点：v-show 与 v-if 的区别 —— v-if 是真的销毁/重建 DOM，
               v-show 只切换 display、DOM 一直存在，切换开销小，
               更适合这种频繁折叠/展开的场景 -->
          <div class="block-body" v-show="ciReport.expanded">
            <!-- 明细网格：CSS grid 两列布局，v-for 遍历该检查项下的所有明细指标 -->
            <div class="detail-grid">
              <div class="detail-item" v-for="detail in ciReport.ciDetailedReportList" :key="detail.cidrId">
                <!-- 指标首行：异常时显示红色"异"字标签（v-if 判断 isError===1）、指标名称、单位 -->
                <div class="detail-line">
                  <span class="error-tag" v-if="detail.isError === 1">异</span>
                  <span class="detail-name">{{ detail.name }}</span>
                  <span class="detail-unit" v-if="detail.unit">{{ detail.unit }}</span>
                </div>
                <!-- 值录入控件按明细类型 detail.type 区分：
                     type===4 是"枚举型"指标（只能二选一），用下拉框 el-select，
                     选中变化时触发 @change 调 updateIsError 实时重算是否异常 -->
                <el-select
                  v-if="detail.type === 4"
                  v-model="detail.value"
                  size="small"
                  @change="updateIsError(detail)"
                >
                  <el-option label="正常" value="正常" />
                  <el-option label="异常" value="异常" />
                </el-select>
                <!-- 其余类型（数字型/文字对照型等）用输入框 el-input，
                     每次输入触发 @input 调 updateIsError 实时重算 -->
                <el-input
                  v-else
                  v-model="detail.value"
                  size="small"
                  @input="updateIsError(detail)"
                />
                <!-- 该指标的正常值范围说明文字；为空时用 || 短路显示 '-' -->
                <div class="detail-range">正常值范围:{{ detail.normalValueString || '-' }}</div>
              </div>
            </div>
            <!-- 保存按钮：把当前检查项的全部明细一次性提交后端入库 -->
            <el-button type="primary" size="small" class="save-btn" @click="saveCiDetailedReport(ciReport)">
              {{ ciReport.ciName }}保存
            </el-button>
          </div>
        </div>

        <!-- 总检结论 -->
        <!-- 总检结论区块：整份报告的"总结论"，由若干结论项组成（表格展示，支持增改删）。
             右上角红色按钮是最后一步"归档"：把订单状态改为 2，
             ★业务约定：归档后订单 state=2（已完成），用户端即可查看本报告 -->
        <div class="ci-block overall-block">
          <div class="block-header">
            <span class="ci-name">总检结论</span>
            <el-button type="danger" size="small" @click="archive">体检套餐总检结果报告归档</el-button>
          </div>
          <div class="block-body">
            <!-- 已有结论项列表（el-table 用法同订单页：:data 传数组、prop 取字段显示） -->
            <el-table :data="overallResultList" size="small">
              <el-table-column prop="orId" label="编号" width="70" align="center" />
              <el-table-column prop="title" label="总检结论项标题" width="220" align="center" />
              <el-table-column prop="content" label="总检结论项内容" min-width="260" align="center" />
              <!-- 操作列：更新 = 把该行数据回填到下方表单进入编辑模式；删除 = 带确认框删除 -->
              <el-table-column label="操作" width="130" align="center">
                <template #default="scope">
                  <el-button type="text" class="warning-btn" @click="handleUpdateResult(scope.row)">更新</el-button>
                  <el-button type="text" class="warning-btn" @click="handleRemoveResult(scope.row)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>

            <!-- 结论项录入/编辑表单：resultMode 决定按钮组显示哪个按钮 ——
                 'add'(添加模式)显示"添加"，'update'(编辑模式)显示"更新"；
                 "清空"按钮恢复添加模式并清空输入 -->
            <div class="result-form">
              <div class="form-label">总检结论项标题</div>
              <el-input v-model="resultForm.title" placeholder="请输入标题" size="small" />
              <div class="form-label">总检结论项内容</div>
              <!-- type="textarea" 多行文本域，:rows 指定显示 3 行高度 -->
              <el-input
                v-model="resultForm.content"
                type="textarea"
                :rows="3"
                placeholder="请输入内容"
                size="small"
              />
              <div class="form-btns">
                <el-button v-if="resultMode === 'add'" type="primary" size="small" @click="handleSaveResult">添加</el-button>
                <el-button v-else type="primary" size="small" @click="handleUpdateSubmit">更新</el-button>
                <el-button type="warning" size="small" @click="clearResultForm">清空</el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
// 导入 common.js 封装好的 axios 实例（baseURL 已指向后端 8083）
import request from '../common'
// ElMessage：顶部轻提示；ElMessageBox：弹出式确认框（删除/归档前二次确认用）
import { ElMessage, ElMessageBox } from 'element-plus'

// 体检报告编辑页组件
export default {
  // 组件名
  name: 'CmsReport',
  // data：页面全部响应式数据
  data() {
    return {
      // 当前登录医生（从 sessionStorage 还原 JSON 字符串，用于头栏显示姓名）；
      // 取不到时用 '{}' 兜底，避免 JSON.parse 报错
      doctor: JSON.parse(sessionStorage.getItem('doctor') || '{}'),
      // 要编辑报告的订单编号：从路由地址的 query 参数里取
      // （订单页跳转时用 $router.push({path:'/report', query:{orderId}}) 带过来的）
      orderId: this.$route.query.orderId,
      // orders：左侧面板显示的订单详情对象（含关联的用户 users、套餐 setmeal）
      orders: {},
      // ciReportList：各检查项报告数组，每个元素含检查项名 ciName、
      // 明细列表 ciDetailedReportList，外加一个前端自用的折叠状态字段 expanded
      ciReportList: [],
      // overallResultList：总检结论项列表（中间表格的数据源）
      overallResultList: [],
      // resultForm：总检结论的录入/编辑表单（orId 有值代表正在编辑某条已有结论）
      resultForm: {
        orId: null,
        title: '',
        content: ''
      },
      // resultMode：表单模式，'add'=添加新结论，'update'=更新已有结论
      resultMode: 'add'
    }
  },
  // created 生命周期钩子：进入页面时做三件初始化 ——
  // 查订单详情（左侧信息）、查检查项报告（中间折叠区块）、查总检结论（下方表格）
  created() {
    // 查订单详情，填充左侧"预约客户信息"面板
    this.loadOrders()
    // 查各检查项报告（该订单无报告模板时，后端自动创建后再查）
    this.loadCiReport()
    // 查总检结论项，填充下方结论表格
    this.loadOverallResult()
  },
  // methods：本页所有数据加载与事件处理方法
  methods: {
    // 查询预约订单详情
    // 功能：根据 orderId 查询订单完整信息（含关联的用户/套餐），刷新左侧客户信息面板
    // 调用接口：POST /orders/getOrdersById，参数 { orderId }
    loadOrders() {
      // POST /orders/getOrdersById：按订单号查订单完整详情（含关联 users/setmeal）
      request.post('/orders/getOrdersById', { orderId: this.orderId }).then((res) => {
        // res.data 为订单对象（空时 {} 兜底），赋给 data.orders 刷新左侧信息面板
        this.orders = res.data || {}
      })
    },
    // 查询检查项报告(无模板时先创建)
    // 功能：加载该订单的分项检查报告（体检套餐里每个检查项目一个区块）
    // 调用接口：① POST /ciReport/listCiReport 查询报告列表；
    //           ② 若还没有报告数据，先调 POST /ciReport/createReportTemplate
    //              让后端按套餐自动生成报告模板，再重新查询一次
    // 分步：① 查询检查项报告列表
    //       ② map 给每个区块补一个前端专用字段 expanded:true（默认展开）——
    //          注意 map 里用 { ...c, expanded: true } 展开原对象生成新对象，
    //          不改动后端返回的原始结构
    //       ③ 若列表为空说明医生第一次编辑该订单的报告 → 先生成模板再重新查询填入页面
    loadCiReport() {
      // ① POST /ciReport/listCiReport：查询该订单的检查项报告列表
      request.post('/ciReport/listCiReport', { orderId: this.orderId }).then((res) => {
        // 后端结果 map 加工：每个区块展开复制并补前端专用字段 expanded:true（默认展开），
        // 不改动后端原始结构；空列表用 [] 兜底
        this.ciReportList = (res.data || []).map((c) => ({ ...c, expanded: true }))
        // ② 列表为空 → 医生第一次编辑该订单报告，先让后端按套餐生成报告模板
        if (this.ciReportList.length === 0) {
          // POST /ciReport/createReportTemplate：生成报告模板（参数同样带 orderId）
          request.post('/ciReport/createReportTemplate', { orderId: this.orderId }).then(() => {
            // ③ 模板生成完成后重新查询一次报告列表
            request.post('/ciReport/listCiReport', { orderId: this.orderId }).then((res2) => {
              // 同样补 expanded 字段后赋给数据源，折叠区块渲染到页面
              this.ciReportList = (res2.data || []).map((c) => ({ ...c, expanded: true }))
            })
          })
        }
      })
    },
    // 折叠/展开区块
    // 功能：点击某检查项标题栏时，把该区块的 expanded 布尔值取反；
    //       模板里 v-show="expanded" 随之显示/隐藏区块内容，箭头图标同步旋转
    toggleBlock(ciReport) {
      // 把该区块的 expanded 布尔值取反：true→false 收起、false→true 展开，
      // 模板里 v-show="ciReport.expanded" 据此显隐，箭头 :class 同步旋转
      ciReport.expanded = !ciReport.expanded
    },
    // 查询总检结果
    // 功能：加载本订单的全部总检结论项，刷新总检表格
    // 调用接口：POST /overallResult/listByOrderId，参数 { orderId }
    loadOverallResult() {
      // POST /overallResult/listByOrderId：查该订单全部总检结论项
      request.post('/overallResult/listByOrderId', { orderId: this.orderId }).then((res) => {
        // 结果数组（空时 [] 兜底）赋给表格数据源，总检表格自动刷新
        this.overallResultList = res.data || []
      })
    },
    // 保存某检查项报告明细
    // 功能：点击某个检查项区块里的"XX保存"按钮，把该检查项下医生录入的全部明细
    //       （value 检查值 + 系统实时重算的 isError 是否异常）一次性批量提交后端入库
    // 调用接口：POST /ciDetailedReport/updateCiDetailedReport
    // 参数：ciReport.ciDetailedReportList —— 明细对象数组（批量更新）
    // 返回值 res.data 是受影响行数：>0 保存成功；=0 提示"没有需要保存的数据"
    saveCiDetailedReport(ciReport) {
      // POST /ciDetailedReport/updateCiDetailedReport：批量保存该检查项全部明细
      // 请求体就是明细数组（医生录入的 value + 实时重算的 isError 已同步在行对象上）
      request.post('/ciDetailedReport/updateCiDetailedReport', ciReport.ciDetailedReportList).then((res) => {
        // res.data 是受影响行数：>0 说明有数据被更新，保存成功弹绿色提示
        if (res.data > 0) {
          ElMessage.success('保存成功')
          // =0 说明没有可保存的数据（医生没改动过）
        } else {
          ElMessage.warning('没有需要保存的数据')
        }
      }).catch(() => {
        // 请求失败（后端未启动/网络异常）弹红色提示
        ElMessage.error('保存失败，请检查服务器是否启动')
      })
    },
    // 根据检查值实时计算是否异常
    // 功能：医生每录入/选择一个检查值，就按指标类型自动重算 isError（1=异常，0=正常），
    //       页面上红色"异"字标签随 v-if 实时显隐
    // 参数：row 当前明细行。isError 的计算规则按指标类型 type 分四种：
    //  · type=1 数值型：value 转数字后与正常区间 [minRange, maxRange] 比较，
    //    低于下限(below)或高于上限(above)即异常。min/max 可能不存在，先判空；
    //    isNaN 过滤掉非数字的非法输入
    //  · type=2 文字对照型：value 有值且与标准值 normalValue 不同即异常
    //  · type=4 枚举型（下拉选"正常/异常"）：选了"异常"就是 1
    //  · 其他类型默认不判异常（0）
    updateIsError(row) {
      // 类型 1 数值型：把录入的检查值转成数字再比较
      if (row.type === 1) {
        // parseFloat 转数字（非法输入得到 NaN，下面用 isNaN 过滤掉）
        const v = parseFloat(row.value)
        // below：是否低于正常下限 —— minRange 存在 且 v 是有效数字 且 v < minRange
        const below = row.minRange !== null && row.minRange !== undefined && !isNaN(v) && v < row.minRange
        // above：是否高于正常上限 —— maxRange 存在 且 v 是有效数字 且 v > maxRange
        const above = row.maxRange !== null && row.maxRange !== undefined && !isNaN(v) && v > row.maxRange
        // 低于下限或高于上限任一成立 → isError=1 异常，否则 0 正常
        row.isError = (below || above) ? 1 : 0
      } else if (row.type === 2) {
        // 类型 2 文字对照型：有值 且 与标准值 normalValue 不一致 → 异常
        row.isError = row.value && row.value !== row.normalValue ? 1 : 0
      } else if (row.type === 4) {
        // 类型 4 枚举型：下拉框选了"异常" → 异常
        row.isError = row.value === '异常' ? 1 : 0
      } else {
        // 其他类型不参与异常判断，默认 0 正常
        row.isError = 0
      }
    },
    // 添加总检结论
    // 功能：添加模式下点击"添加"按钮，把表单里的新结论项保存到该订单下
    // 调用接口：POST /overallResult/save，参数 { title, content, orderId }
    // 分步：① 非空校验（标题、内容都必填，缺了弹黄色警告）
    //       ② 发请求，res.data>0 表示成功 → 清空表单并重新加载结论列表
    //       ③ 否则弹"添加失败"
    handleSaveResult() {
      // ① 非空校验：标题或内容任一为空 → 弹黄色警告并 return 终止，不发请求
      if (!this.resultForm.title || !this.resultForm.content) {
        ElMessage.warning('请输入标题和内容')
        return
      }
      // ② POST /overallResult/save：新增结论项（orderId 标明归属哪个订单）
      request.post('/overallResult/save', {
        // 标题取表单输入
        title: this.resultForm.title,
        // 内容取表单输入
        content: this.resultForm.content,
        // 归属的订单编号
        orderId: this.orderId
      }).then((res) => {
        // res.data 受影响行数 >0 → 添加成功
        if (res.data > 0) {
          ElMessage.success('添加成功')
          // 清空表单、恢复添加模式
          this.clearResultForm()
          // 重新加载结论列表，刷新表格显示新增项
          this.loadOverallResult()
          // 否则弹红色"添加失败"
        } else {
          ElMessage.error('添加失败')
        }
      })
    },
    // 回填进入更新模式
    // 功能：点击表格某行"更新"按钮 —— 把该行数据回填到下方表单，
    //       resultMode 改为 'update'（按钮随之从"添加"切成"更新"），
    //       orId 一并存入表单，提交时后端才知道要修改哪一条结论
    handleUpdateResult(row) {
      // 切换为编辑模式：表单下方按钮组由"添加"切成"更新"（模板 v-if/v-else 控制）
      this.resultMode = 'update'
      // 把该行数据回填表单：orId 记录要修改哪条结论（提交时后端据此定位），其余供医生修改
      this.resultForm = {
        // 结论项编号
        orId: row.orId,
        // 回填原标题
        title: row.title,
        // 回填原内容
        content: row.content
      }
    },
    // 提交更新
    // 功能：更新模式下点击"更新"按钮，把修改后的结论项提交后端
    // 调用接口：POST /overallResult/update，参数 { orId, title, content, orderId }
    // 成功（res.data>0）后清空表单、刷新列表，表单自动恢复为添加模式
    handleUpdateSubmit() {
      // ① 非空校验（与添加时相同）：标题、内容都必填
      if (!this.resultForm.title || !this.resultForm.content) {
        ElMessage.warning('请输入标题和内容')
        return
      }
      // ② POST /overallResult/update：提交修改（orId 指明更新哪条结论）
      request.post('/overallResult/update', {
        // 要修改的结论项编号
        orId: this.resultForm.orId,
        // 修改后的标题
        title: this.resultForm.title,
        // 修改后的内容
        content: this.resultForm.content,
        // 归属的订单编号
        orderId: this.orderId
      }).then((res) => {
        // 受影响行数 >0 → 更新成功：清空表单（自动恢复添加模式）并刷新列表
        if (res.data > 0) {
          ElMessage.success('更新成功')
          this.clearResultForm()
          this.loadOverallResult()
          // 否则弹红色"更新失败"
        } else {
          ElMessage.error('更新失败')
        }
      })
    },
    // 删除总检结论
    // 功能：点击某行"删除"按钮，删除该条总检结论
    // 流程：先弹 ElMessageBox.confirm 二次确认框（防止误删）——
    //       点"确定"走 .then：调 POST /overallResult/remove，参数 { orId }，
    //       删除成功（res.data>0）后刷新列表；点"取消"走 .catch，什么都不做
    handleRemoveResult(row) {
      // ① 先弹 ElMessageBox.confirm 二次确认框（防止误删）：
      //    点"确定"走 .then 执行删除；点"取消"走 .catch 什么都不做
      ElMessageBox.confirm('确定要删除这条总检结论吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // ② POST /overallResult/remove：删除该条结论（参数 orId 指明删哪条）
        request.post('/overallResult/remove', { orId: row.orId }).then((res) => {
          // 受影响行数 >0 → 删除成功，刷新结论列表
          if (res.data > 0) {
            ElMessage.success('删除成功')
            this.loadOverallResult()
            // 否则弹红色"删除失败"
          } else {
            ElMessage.error('删除失败')
          }
        })
      }).catch(() => {})
    },
    // 清空总检表单
    // 功能：点击"清空"按钮或添加/更新成功后调用 —— 恢复添加模式、
    //       表单重置为初始空值（orId 必须清空，避免下次"添加"误带旧 id 变成更新）
    clearResultForm() {
      // 恢复添加模式：按钮组由"更新"切回"添加"
      this.resultMode = 'add'
      // 表单重置为初始空值；orId 必须清成 null，
      // 否则下次点"添加"会误带旧编号，被后端当成更新处理
      this.resultForm = {
        orId: null,
        title: '',
        content: ''
      }
    },
    // 归档
    // 功能：点击红色"体检套餐总检结果报告归档"按钮 —— 报告编辑完成的最后一步
    // ★业务约定：订单 state 1=待体检(未归档，用户不可见) → 2=已完成(已归档，用户端可查看报告)
    // 调用接口：POST /orders/updateOrdersState，参数 { orderId, state: 2 }
    // 流程：① 先弹确认框（归档后用户即可看到报告，务必二次确认）
    //       ② 确认后把订单状态更新为 2；成功则提示"归档成功"并跳回订单页
    //       ③ 点"取消"走 .catch，不做任何操作
    archive() {
      // ① 先弹确认框：归档后用户即可查看报告，属于不可逆的关键操作，务必二次确认
      ElMessageBox.confirm('归档后用户即可查看本报告，确定归档吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // ② POST /orders/updateOrdersState：把订单状态改为 2（已完成/已归档）
        // ★业务约定：state 1=待体检(未归档) → 2=已完成(已归档，用户端可查看报告)
        request.post('/orders/updateOrdersState', { orderId: this.orderId, state: 2 }).then((res) => {
          // 受影响行数 >0 → 归档成功：弹提示并跳回订单管理页
          if (res.data > 0) {
            ElMessage.success('归档成功')
            this.$router.push('/orders')
            // 否则弹红色"归档失败"
          } else {
            ElMessage.error('归档失败')
          }
        })
        // ③ 点"取消"走 .catch，不做任何操作
      }).catch(() => {})
    },
    // 工具方法：性别数字转中文（1=男，0=女，其他/空 显示 '-'）
    formatSex(sex) {
      // 性别为 1 → 显示"男"
      if (sex === 1) return '男'
      // 性别为 0 → 显示"女"
      if (sex === 0) return '女'
      // 其他/空值 → 显示占位符 "-"
      return '-'
    }
  }
}
</script>

<style scoped>
/* ==================================================================
   报告编辑页样式（scoped：只作用于本组件）
   布局：.header 头栏；.main 左右两栏 —— 左侧 250px 信息面板(.info-panel，
   信息表是 label/value 两列的行式结构)；右侧 .edit-panel 弹性区域；
   .ci-block 检查项折叠区块（圆角边框，标题栏浅灰底可点击）；
   .detail-grid 明细两列网格；.error-tag 红色"异"字标签；
   .arrow.collapsed 箭头旋转动画；.result-form 总检结论表单区
   ================================================================== */
/* .page：整页容器 —— 最小高度占满视口、白底 */
.page {
  min-height: 100vh;
  background: #fff;
}

/* .header：顶部头栏 —— 固定 56px 高、白底、底部 1px 分隔线，
   flex + space-between 让左侧 Logo 与右侧医生姓名分居两端 */
.header {
  height: 56px;
  background: #fff;
  border-bottom: 1px solid #e5e5e5;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
}

/* .header-title：头栏左侧标题组 —— flex 排列，baseline 基线对齐，
   gap 10px 控制"Neusoft"与系统名称两个 span 的间距 */
.header-title {
  display: flex;
  align-items: baseline;
  gap: 10px;
}

/* .neusoft：头栏 Logo 字样 —— 22px 加粗斜体主题蓝 */
.neusoft {
  font-size: 22px;
  font-weight: bold;
  font-style: italic;
  color: #0b57a4;
}

/* .sys-name：系统名称"东软体检报告管理系统" —— 17px 加粗主题蓝 */
.sys-name {
  font-size: 17px;
  font-weight: bold;
  color: #0b57a4;
}

/* .header-right：头栏右侧医生姓名 —— 14px 灰色小字 */
.header-right {
  font-size: 14px;
  color: #888;
}

/* .main：头栏下方主体区 —— flex 左右两栏布局，stretch 让两栏等高 */
.main {
  display: flex;
  align-items: stretch;
}

/* .info-panel：左侧客户信息面板 —— 固定宽 250px，flex-shrink:0 不被右侧挤压，
   蓝灰底色 + 内边距留白 */
.info-panel {
  width: 250px;
  flex-shrink: 0;
  background: #dfe8f3;
  padding: 16px 14px;
}

/* .panel-title：面板标题"预约客户信息" —— 15px 加粗深灰，下外边距与信息表隔开 */
.panel-title {
  font-size: 15px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}

/* .info-table：信息表外壳 —— 只负责画外边框（浅蓝灰 1px），行由 .info-row 组成 */
.info-table {
  border: 1px solid #b9cbe2;
}

/* .info-row：信息表每一行 —— flex 左右两列（label 标签 + value 值），
   行与行之间用 1px 底部分隔线，13px 字号 */
.info-row {
  display: flex;
  border-bottom: 1px solid #b9cbe2;
  font-size: 13px;
}

/* .info-row:last-child：最后一行去掉底部分隔线（外框已有边框，避免双线） */
.info-row:last-child {
  border-bottom: none;
}

/* .info-row .label：行左侧标签列 —— 固定宽 90px 不被压缩，深一点的蓝灰底色，
   内边距撑起行高 */
.info-row .label {
  width: 90px;
  flex-shrink: 0;
  background: #c7d6ea;
  color: #444;
  padding: 8px 10px;
}

/* .info-row .value：行右侧值列 —— flex:1 占满剩余宽度白底，
   word-break:break-all 让长内容（如手机号）自动换行不撑破表格 */
.info-row .value {
  flex: 1;
  background: #fff;
  color: #333;
  padding: 8px 10px;
  word-break: break-all;
}

/* .query-btn："查询体检用户"按钮 —— 宽度撑满面板、与信息表拉开 16px 间距 */
.query-btn {
  width: 100%;
  margin-top: 16px;
}

/* .edit-panel：右侧报告编辑区 —— flex:1 弹性占满剩余宽度 */
.edit-panel {
  flex: 1;
  padding: 16px 20px;
}

/* .ci-block：检查项折叠区块 —— 1px 边框 + 6px 圆角，块间 16px 间距，
   overflow:hidden 让内部背景色不溢出圆角 */
.ci-block {
  border: 1px solid #e3e3e3;
  border-radius: 6px;
  margin-bottom: 16px;
  overflow: hidden;
}

/* .block-header：区块标题栏 —— flex 两端对齐（左：检查项名，右：箭头/归档按钮），
   浅灰蓝底色；cursor:pointer 提示可点击（折叠/展开） */
.block-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 14px;
  background: #f7f9fc;
  cursor: pointer;
}

/* .overall-block .block-header：总检结论区的标题栏 —— 不可折叠，改回默认箭头光标 */
.overall-block .block-header {
  cursor: default;
}

/* .ci-name：检查项名称文字 —— 14px 灰色 */
.ci-name {
  font-size: 14px;
  color: #888;
}

/* .arrow：折叠指示小箭头 —— 灰色，transition 让旋转有 0.2s 过渡动画 */
.arrow {
  color: #aaa;
  transition: transform 0.2s;
}

/* .arrow.collapsed：折叠状态时箭头旋转 -90 度（由模板 :class 动态追加此类） */
.arrow.collapsed {
  transform: rotate(-90deg);
}

/* .block-body：区块内容区 —— 四周 14px 内边距，随 v-show 显隐 */
.block-body {
  padding: 14px;
}

/* .detail-grid：检查明细网格 —— CSS Grid 两列布局（1fr 1fr 平分宽度），
   行间距 12px、列间距 24px */
.detail-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 24px;
}

/* .detail-item .detail-line：明细首行（异常标签+指标名+单位）——
   flex 横排垂直居中，gap 6px 控制元素间距，13px 深灰字 */
.detail-item .detail-line {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 4px;
  font-size: 13px;
  color: #333;
}

/* .error-tag：红色"异"字异常标签 —— 14px 见方的小方块，
   红底白字居中，随模板 v-if="isError===1" 显隐 */
.error-tag {
  display: inline-block;
  width: 14px;
  height: 14px;
  line-height: 14px;
  text-align: center;
  background: #fa5151;
  color: #fff;
  font-size: 10px;
  border-radius: 2px;
  flex-shrink: 0;
}

/* .detail-unit：指标单位文字 —— 12px 浅灰色弱化显示 */
.detail-unit {
  color: #999;
  font-size: 12px;
}

/* .detail-range：正常值范围说明文字 —— 12px 浅灰小字，与上方控件隔 4px */
.detail-range {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

/* .save-btn：检查项"XX保存"按钮 —— 与上方明细网格拉开 14px 间距 */
.save-btn {
  margin-top: 14px;
}

/* .warning-btn：总检表格操作列"更新/删除"文字按钮 —— 染橙色警示色 */
.warning-btn {
  color: #e6a23c;
}

/* .result-form：总检结论录入/编辑表单区 —— 与表格隔 16px，限宽 560px 避免过长 */
.result-form {
  margin-top: 16px;
  max-width: 560px;
}

/* .form-label：表单文字标签（标题/内容）—— 13px 灰色，控制与输入框间距 */
.form-label {
  font-size: 13px;
  color: #555;
  margin: 10px 0 4px;
}

/* .form-btns：添加/更新/清空按钮组 —— 与表单隔 12px 间距 */
.form-btns {
  margin-top: 12px;
}
</style>
