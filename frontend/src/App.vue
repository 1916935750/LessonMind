<template>
  <Transition name="fade">
    <div v-if="!token" class="auth-shell">
      <section class="auth-visual">
        <div class="auth-brand">
          <div class="brand-mark">LM</div>
          <div>
            <h1>LessonMind</h1>
            <p>教案上传与 AI 辅助解析系统</p>
          </div>
        </div>
        <div class="auth-copy">
          <span>Teaching Intelligence</span>
          <h2>让教案管理、预览和解析流程更清晰。</h2>
          <p>支持文件上传、PDF 预览、AI mock 解析、JWT 登录态和操作日志记录。</p>
        </div>
      </section>

      <section class="auth-panel">
        <div class="auth-tabs">
          <button type="button" :class="{ active: authMode === 'login' }" @click="authMode = 'login'">登录</button>
          <button type="button" :class="{ active: authMode === 'register' }" @click="authMode = 'register'">注册</button>
        </div>

        <Transition name="slide-fade" mode="out-in">
          <form v-if="authMode === 'login'" key="login" class="auth-form" @submit.prevent="login">
            <div>
              <h2>欢迎回来</h2>
              <p>默认账号已自动填充，可直接登录体验系统。</p>
            </div>
            <div class="field">
              <label>账号</label>
              <div class="input-wrap">
                <UserRound :size="18" />
                <input v-model.trim="loginForm.username" autocomplete="username" placeholder="请输入账号" />
              </div>
            </div>
            <div class="field">
              <label>密码</label>
              <div class="input-wrap">
                <LockKeyhole :size="18" />
                <input
                  v-model="loginForm.password"
                  :type="showLoginPassword ? 'text' : 'password'"
                  autocomplete="current-password"
                  placeholder="请输入密码"
                />
                <button class="plain-icon" type="button" @click="showLoginPassword = !showLoginPassword">
                  <EyeOff v-if="showLoginPassword" :size="18" />
                  <Eye v-else :size="18" />
                </button>
              </div>
            </div>
            <button class="primary-button full" type="submit" :disabled="authLoading">
              <LoaderCircle v-if="authLoading" class="spin" :size="18" />
              <LogIn v-else :size="18" />
              {{ authLoading ? '登录中' : '登录系统' }}
            </button>
          </form>

          <form v-else key="register" class="auth-form" @submit.prevent="register">
            <div>
              <h2>创建账号</h2>
              <p>账号和密码会先做安全校验，密码只保存加盐哈希。</p>
            </div>
            <div class="field">
              <label>账号</label>
              <div class="input-wrap">
                <UserRound :size="18" />
                <input v-model.trim="registerForm.username" placeholder="4-20位字母、数字或下划线" />
              </div>
            </div>
            <div class="field">
              <label>昵称</label>
              <div class="input-wrap">
                <BadgeCheck :size="18" />
                <input v-model.trim="registerForm.nickname" placeholder="用于页面展示，可选" />
              </div>
            </div>
            <div class="field">
              <label>密码</label>
              <div class="input-wrap">
                <LockKeyhole :size="18" />
                <input v-model="registerForm.password" :type="showRegisterPassword ? 'text' : 'password'" placeholder="8-32位，至少包含三类字符" />
                <button class="plain-icon" type="button" @click="showRegisterPassword = !showRegisterPassword">
                  <EyeOff v-if="showRegisterPassword" :size="18" />
                  <Eye v-else :size="18" />
                </button>
              </div>
            </div>
            <div class="field">
              <label>确认密码</label>
              <div class="input-wrap">
                <ShieldCheck :size="18" />
                <input v-model="registerForm.confirmPassword" :type="showRegisterPassword ? 'text' : 'password'" placeholder="请再次输入密码" />
              </div>
            </div>
            <button class="primary-button full" type="submit" :disabled="authLoading">
              <LoaderCircle v-if="authLoading" class="spin" :size="18" />
              <UserPlus v-else :size="18" />
              {{ authLoading ? '注册中' : '注册并登录' }}
            </button>
          </form>
        </Transition>
      </section>

      <Toast :message="message" />
    </div>
  </Transition>

  <div v-if="token" class="shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">LM</div>
        <div>
          <h1>LessonMind</h1>
          <p>{{ currentUser?.nickname || currentUser?.username }}</p>
        </div>
      </div>

      <nav class="nav">
        <button
          v-for="item in navItems"
          :key="item.key"
          class="nav-item"
          :class="{ active: currentView === item.key }"
          type="button"
          @click="switchView(item.key)"
        >
          <component :is="item.icon" :size="18" />
          {{ item.label }}
        </button>
      </nav>

      <button class="logout-button" type="button" @click="logout">
        <LogOut :size="17" />
        退出登录
      </button>
    </aside>

    <main class="workspace">
      <header class="topbar">
        <div>
          <p class="eyebrow">{{ activeMeta.eyebrow }}</p>
          <h2>{{ activeMeta.title }}</h2>
        </div>
        <button class="ghost-button" type="button" @click="loadFiles" :disabled="loadingList">
          <RefreshCw :class="{ spin: loadingList }" :size="17" />
          刷新数据
        </button>
      </header>

      <Toast :message="message" />

      <Transition name="page" mode="out-in">
        <section v-if="currentView === 'dashboard'" key="dashboard" class="page-stack">
          <div class="summary-grid">
            <button class="metric clickable" type="button" @click="switchView('files')">
              <span>文件总数</span>
              <strong>{{ pageState.total }}</strong>
            </button>
            <button class="metric clickable" type="button" @click="switchView('parse')">
              <span>已解析</span>
              <strong>{{ statusCount.PARSED }}</strong>
            </button>
            <button class="metric clickable" type="button" @click="switchView('parse')">
              <span>待解析</span>
              <strong>{{ statusCount.UPLOADED + statusCount.FAILED }}</strong>
            </button>
            <button class="metric clickable" type="button" @click="switchView('upload')">
              <span>快速上传</span>
              <strong><UploadCloud :size="28" /></strong>
            </button>
          </div>

          <div class="dashboard-grid">
            <section class="panel">
              <div class="panel-heading">
                <div>
                  <h3>最近上传</h3>
                  <p>点击文件名进入详情页</p>
                </div>
                <button class="secondary-button" type="button" @click="switchView('files')">查看全部</button>
              </div>
              <FileTable
                :files="files.slice(0, 6)"
                :selected-id="selectedId"
                compact
                @detail="openDetail"
                @preview="openPreview"
                @parse="parseFile"
                @delete="deleteFile"
              />
            </section>

            <section class="panel health-panel">
              <div class="panel-heading">
                <div>
                  <h3>解析状态</h3>
                  <p>当前页文件状态分布</p>
                </div>
              </div>
              <div class="status-board">
                <div v-for="item in statusCards" :key="item.status" class="status-card">
                  <span class="status-pill" :class="item.status">{{ statusText(item.status) }}</span>
                  <strong>{{ item.count }}</strong>
                  <p>{{ item.hint }}</p>
                </div>
              </div>
            </section>
          </div>
        </section>

        <section v-else-if="currentView === 'upload'" key="upload" class="single-page">
          <div class="panel upload-page-panel">
            <div class="panel-heading">
              <div>
                <h3>上传教案文件</h3>
                <p>上传人自动记录为当前登录用户：{{ currentUser?.nickname || currentUser?.username }}</p>
              </div>
              <FileUp :size="22" />
            </div>
            <div class="upload-layout">
              <label
                class="dropzone large"
                :class="{ dragging: dragging, selected: selectedFile }"
                @dragover.prevent="dragging = true"
                @dragleave.prevent="dragging = false"
                @drop.prevent="handleDrop"
              >
                <input type="file" accept=".pdf,.doc,.docx" @change="handleFileChange" />
                <UploadCloud :size="38" />
                <strong>{{ selectedFile ? selectedFile.name : '选择或拖入教案文件' }}</strong>
                <span>{{ selectedFile ? formatBytes(selectedFile.size) : 'PDF / DOC / DOCX，最大 50MB' }}</span>
              </label>
              <div class="upload-form">
                <div class="upload-user-card">
                  <UserRound :size="20" />
                  <div>
                    <span>当前上传人</span>
                    <strong>{{ currentUser?.nickname || currentUser?.username }}</strong>
                  </div>
                </div>
                <button class="primary-button full" type="button" @click="uploadFile" :disabled="uploading">
                  <LoaderCircle v-if="uploading" class="spin" :size="18" />
                  <UploadCloud v-else :size="18" />
                  {{ uploading ? '上传中' : '上传文件' }}
                </button>
                <button class="secondary-button full" type="button" @click="switchView('files')">查看文件列表</button>
              </div>
            </div>
          </div>
        </section>

        <section v-else-if="currentView === 'files'" key="files" class="single-page">
          <div class="panel">
            <div class="panel-heading">
              <div>
                <h3>文件列表</h3>
                <p>查看详情、预览文件或发起 AI 解析</p>
              </div>
              <div class="list-actions">
                <button class="danger-button" type="button" :disabled="selectedDeleteIds.length === 0" @click="batchDeleteSelected">
                  <Trash2 :size="16" />
                  删除选中
                </button>
                <select v-model.number="pageState.size" @change="changePageSize">
                  <option :value="5">5 条</option>
                  <option :value="10">10 条</option>
                  <option :value="20">20 条</option>
                </select>
              </div>
            </div>
            <FileTable
              :files="files"
              :selected-id="selectedId"
              :selected-delete-ids="selectedDeleteIds"
              selectable
              @detail="openDetail"
              @preview="openPreview"
              @parse="parseFile"
              @delete="deleteFile"
              @toggle-select="toggleDeleteSelection"
              @toggle-all="toggleAllDeleteSelection"
            />
            <Pager :page-state="pageState" @change="changePage" />
          </div>
        </section>

        <section v-else-if="currentView === 'parse'" key="parse" class="single-page">
          <div class="parse-layout">
            <section class="panel">
              <div class="panel-heading">
                <div>
                  <h3>解析中心</h3>
                  <p>集中查看待解析、解析中和已解析文件</p>
                </div>
              </div>
              <div class="parse-list">
                <button
                  v-for="file in files"
                  :key="file.id"
                  type="button"
                  class="parse-item"
                  :class="{ active: selectedId === file.id }"
                  @click="openDetail(file.id, false)"
                >
                  <FileText :size="18" />
                  <div>
                    <strong>{{ file.originalName }}</strong>
                    <span>{{ file.uploader }} · {{ formatTime(file.uploadTime) }}</span>
                  </div>
                  <span class="status-pill" :class="file.status">{{ statusText(file.status) }}</span>
                </button>
                <div v-if="files.length === 0" class="empty-state compact">
                  <FileSearch :size="30" />
                  <span>暂无文件</span>
                </div>
              </div>
            </section>

            <section class="panel parse-workbench">
              <div class="panel-heading">
                <div>
                  <h3>解析详情</h3>
                  <p>{{ detail ? detail.originalName : '选择左侧文件后查看解析结果' }}</p>
                </div>
                <button v-if="detail" class="primary-button inline" type="button" :disabled="!canParse(detail) || parsingTask" @click="parseFile(detail)">
                  <WandSparkles :size="17" />
                  开始解析
                </button>
              </div>
              <ParseResultCard :detail="detail" />
            </section>
          </div>
        </section>

        <section v-else key="detail" class="single-page">
          <div v-if="!detail" class="panel empty-state">
            <FileSearch :size="34" />
            <span>请选择一个文件</span>
          </div>
          <div v-else class="detail-page-grid">
            <section class="panel">
              <div class="panel-heading">
                <div>
                  <h3>文件详情</h3>
                  <p>{{ detail.originalName }}</p>
                </div>
                <button class="secondary-button" type="button" @click="openPreview(detail)">
                  <Eye :size="17" />
                  预览
                </button>
              </div>
              <div class="detail-meta">
                <div><span>ID</span><strong>{{ detail.id }}</strong></div>
                <div><span>文件类型</span><strong>{{ detail.fileType }}</strong></div>
                <div><span>文件大小</span><strong>{{ formatBytes(detail.fileSize) }}</strong></div>
                <div><span>上传人</span><strong>{{ detail.uploader }}</strong></div>
                <div><span>上传时间</span><strong>{{ formatTime(detail.uploadTime) }}</strong></div>
                <div><span>状态</span><strong><span class="status-pill" :class="detail.status">{{ statusText(detail.status) }}</span></strong></div>
              </div>
            </section>
            <section class="panel">
              <div class="panel-heading">
                <div>
                  <h3>AI 解析结果</h3>
                  <p>标题、年级、学科、目标、关键词和摘要</p>
                </div>
                <div class="detail-actions">
                  <button class="primary-button inline" type="button" :disabled="!canParse(detail) || parsingTask" @click="parseFile(detail)">
                    <WandSparkles :size="17" />
                    AI 解析
                  </button>
                  <button class="danger-button inline" type="button" :disabled="detail.status === 'PARSING'" @click="deleteFile(detail)">
                    <Trash2 :size="16" />
                    删除
                  </button>
                </div>
              </div>
              <ParseResultCard :detail="detail" />
            </section>
          </div>
        </section>
      </Transition>
    </main>

    <Transition name="modal">
      <div v-if="previewFile" class="modal-backdrop" @click.self="closePreview">
        <section class="preview-modal">
          <header class="modal-head">
            <div>
              <h3>{{ previewFile.originalName }}</h3>
              <p>{{ previewFile.fileType }} · {{ formatBytes(previewFile.fileSize) }}</p>
            </div>
            <div class="modal-actions">
              <a class="secondary-link" :href="previewUrl" target="_blank" rel="noreferrer">新窗口打开</a>
              <button class="icon-button" type="button" title="关闭预览" @click="closePreview">
                <X :size="18" />
              </button>
            </div>
          </header>
          <iframe v-if="previewFile.fileType === 'PDF'" class="preview-frame" :src="previewUrl" title="文件预览"></iframe>
          <div v-else class="doc-preview-note">
            <FileText :size="42" />
            <strong>浏览器通常不能直接内嵌预览 DOC / DOCX</strong>
            <span>请点击“新窗口打开”，浏览器会按本机能力打开或下载该文件。</span>
          </div>
        </section>
      </div>
    </Transition>

    <Transition name="modal">
      <div v-if="parsingTask" class="modal-backdrop soft">
        <section class="parse-modal">
          <div class="parse-orbit">
            <LoaderCircle class="spin" :size="40" />
          </div>
          <h3>{{ parsingTask.name }} 正在解析中</h3>
          <p>AI 正在提取标题、年级、学科、教学目标、关键词和摘要，请稍候。</p>
        </section>
      </div>
    </Transition>

    <Transition name="modal">
      <div v-if="deleteConfirm.visible" class="modal-backdrop soft" @click.self="closeDeleteConfirm">
        <section class="confirm-modal">
          <div class="confirm-icon">
            <Trash2 :size="30" />
          </div>
          <h3>{{ deleteConfirm.title }}</h3>
          <p>{{ deleteConfirm.message }}</p>
          <div class="confirm-actions">
            <button class="secondary-button" type="button" @click="closeDeleteConfirm">取消</button>
            <button class="danger-button" type="button" @click="confirmDelete">
              <Trash2 :size="16" />
              确认删除
            </button>
          </div>
        </section>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { computed, defineComponent, h, onMounted, reactive, ref } from 'vue'
import {
  AlertCircle,
  BadgeCheck,
  BarChart3,
  CheckCircle2,
  ChevronLeft,
  ChevronRight,
  Clock3,
  Eye,
  EyeOff,
  FileSearch,
  FileText,
  FileUp,
  LayoutDashboard,
  LoaderCircle,
  LockKeyhole,
  LogIn,
  LogOut,
  RefreshCw,
  ShieldCheck,
  Trash2,
  UploadCloud,
  UserPlus,
  UserRound,
  WandSparkles,
  X
} from 'lucide-vue-next'

const navItems = [
  { key: 'dashboard', label: '工作台', icon: LayoutDashboard },
  { key: 'upload', label: '上传教案', icon: FileUp },
  { key: 'files', label: '文件列表', icon: FileText },
  { key: 'parse', label: '解析中心', icon: WandSparkles }
]

const viewMeta = {
  dashboard: { eyebrow: 'Overview', title: '数据概览' },
  upload: { eyebrow: 'Upload', title: '上传教案文件' },
  files: { eyebrow: 'Files', title: '文件管理' },
  parse: { eyebrow: 'AI Parse', title: '解析中心' },
  detail: { eyebrow: 'Detail', title: '文件详情' }
}

const token = ref(localStorage.getItem('lesson_token') || '')
const currentUser = ref(readStoredUser())
const authMode = ref('login')
const authLoading = ref(false)
const showLoginPassword = ref(false)
const showRegisterPassword = ref(false)
const loginForm = reactive({ username: 'admin', password: 'Admin@123456' })
const registerForm = reactive({ username: '', nickname: '', password: '', confirmPassword: '' })

const currentView = ref('dashboard')
const files = ref([])
const detail = ref(null)
const selectedId = ref(null)
const selectedDeleteIds = ref([])
const selectedFile = ref(null)
const previewFile = ref(null)
const dragging = ref(false)
const uploading = ref(false)
const loadingList = ref(false)
const parsingTask = ref(null)
const deleteConfirm = reactive({
  visible: false,
  mode: 'single',
  ids: [],
  file: null,
  title: '',
  message: ''
})
const message = reactive({ type: 'success', text: '' })
const pageState = reactive({ page: 1, size: 10, total: 0, pages: 0 })

const activeMeta = computed(() => viewMeta[currentView.value] || viewMeta.dashboard)
const previewUrl = computed(() => previewFile.value ? `/api/files/${previewFile.value.id}/preview?token=${encodeURIComponent(token.value)}` : '')

const statusCount = computed(() => files.value.reduce((acc, item) => {
  acc[item.status] = (acc[item.status] || 0) + 1
  return acc
}, { UPLOADED: 0, PARSING: 0, PARSED: 0, FAILED: 0 }))

const statusCards = computed(() => [
  { status: 'UPLOADED', count: statusCount.value.UPLOADED, hint: '可发起解析' },
  { status: 'PARSING', count: statusCount.value.PARSING, hint: '正在处理' },
  { status: 'PARSED', count: statusCount.value.PARSED, hint: '已生成结果' },
  { status: 'FAILED', count: statusCount.value.FAILED, hint: '可重新解析' }
])

onMounted(() => {
  if (token.value) loadFiles()
})

async function request(url, options = {}) {
  const headers = new Headers(options.headers || {})
  if (token.value) headers.set('Authorization', `Bearer ${token.value}`)
  const response = await fetch(url, { ...options, headers })
  const payload = await response.json().catch(() => null)
  if (!response.ok || !payload?.success) {
    if (payload?.code === 401) logout(false)
    throw new Error(payload?.message || '请求失败')
  }
  return payload.data
}

async function login() {
  authLoading.value = true
  try {
    const data = await request('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(loginForm)
    })
    setSession(data)
    showMessage('success', '登录成功，欢迎回来')
    await loadFiles()
  } catch (error) {
    showMessage('error', error.message)
  } finally {
    authLoading.value = false
  }
}

async function register() {
  const error = validateRegisterForm()
  if (error) {
    showMessage('error', error)
    return
  }
  authLoading.value = true
  try {
    const data = await request('/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(registerForm)
    })
    setSession(data)
    showMessage('success', '注册成功，已自动登录')
    await loadFiles()
  } catch (error) {
    showMessage('error', error.message)
  } finally {
    authLoading.value = false
  }
}

function setSession(data) {
  token.value = data.token
  currentUser.value = data.user
  localStorage.setItem('lesson_token', data.token)
  localStorage.setItem('lesson_user', JSON.stringify(data.user))
}

function logout(showTip = true) {
  token.value = ''
  currentUser.value = null
  files.value = []
  detail.value = null
  selectedId.value = null
  localStorage.removeItem('lesson_token')
  localStorage.removeItem('lesson_user')
  if (showTip) showMessage('success', '已退出登录')
}

async function loadFiles() {
  loadingList.value = true
  try {
    const data = await request(`/api/files?page=${pageState.page}&size=${pageState.size}`)
    files.value = data.records || []
    pageState.page = data.page || 1
    pageState.size = data.size || pageState.size
    pageState.total = data.total || 0
    pageState.pages = data.pages || 0
    if (selectedId.value) await refreshDetail(false)
    selectedDeleteIds.value = selectedDeleteIds.value.filter((id) => files.value.some((file) => file.id === id))
  } catch (error) {
    showMessage('error', error.message)
  } finally {
    loadingList.value = false
  }
}

async function deleteFile(fileOrId) {
  const file = typeof fileOrId === 'object' ? fileOrId : files.value.find((item) => item.id === fileOrId) || detail.value
  const id = typeof fileOrId === 'object' ? fileOrId.id : fileOrId
  const name = file?.originalName || '该文件'
  openDeleteConfirm({
    mode: 'single',
    ids: [id],
    file,
    title: '删除文件',
    message: `确认删除「${name}」吗？删除后文件记录、解析结果和本地文件都会被清理。`
  })
}

async function performDeleteFile(fileOrId) {
  const file = typeof fileOrId === 'object' ? fileOrId : files.value.find((item) => item.id === fileOrId) || detail.value
  const id = typeof fileOrId === 'object' ? fileOrId.id : fileOrId
  const name = file?.originalName || '该文件'
  try {
    await request(`/api/files/${id}`, { method: 'DELETE' })
    showMessage('success', `${name} 已删除`)
    if (selectedId.value === id) {
      selectedId.value = null
      detail.value = null
      currentView.value = 'files'
    }
    selectedDeleteIds.value = selectedDeleteIds.value.filter((item) => item !== id)
    await loadFiles()
  } catch (error) {
    showMessage('error', error.message)
  }
}

async function batchDeleteSelected() {
  if (selectedDeleteIds.value.length === 0) return
  openDeleteConfirm({
    mode: 'batch',
    ids: [...selectedDeleteIds.value],
    file: null,
    title: '批量删除文件',
    message: `确认删除选中的 ${selectedDeleteIds.value.length} 条记录吗？删除后会同步清理解析结果和本地文件。`
  })
}

async function performBatchDeleteSelected(ids) {
  try {
    await request('/api/files/batch-delete', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ ids })
    })
    showMessage('success', `已删除 ${ids.length} 条记录`)
    if (ids.includes(selectedId.value)) {
      selectedId.value = null
      detail.value = null
    }
    selectedDeleteIds.value = []
    await loadFiles()
  } catch (error) {
    showMessage('error', error.message)
  }
}

function openDeleteConfirm({ mode, ids, file, title, message }) {
  deleteConfirm.visible = true
  deleteConfirm.mode = mode
  deleteConfirm.ids = ids
  deleteConfirm.file = file
  deleteConfirm.title = title
  deleteConfirm.message = message
}

function closeDeleteConfirm() {
  deleteConfirm.visible = false
}

async function confirmDelete() {
  const mode = deleteConfirm.mode
  const ids = [...deleteConfirm.ids]
  const file = deleteConfirm.file
  closeDeleteConfirm()
  if (mode === 'single') {
    await performDeleteFile(file || ids[0])
  } else {
    await performBatchDeleteSelected(ids)
  }
}

function toggleDeleteSelection(id) {
  selectedDeleteIds.value = selectedDeleteIds.value.includes(id)
    ? selectedDeleteIds.value.filter((item) => item !== id)
    : [...selectedDeleteIds.value, id]
}

function toggleAllDeleteSelection() {
  const selectableIds = files.value.filter((file) => file.status !== 'PARSING').map((file) => file.id)
  const allSelected = selectableIds.length > 0 && selectableIds.every((id) => selectedDeleteIds.value.includes(id))
  selectedDeleteIds.value = allSelected ? [] : selectableIds
}

function switchView(view) {
  currentView.value = view
}

function handleFileChange(event) {
  const file = event.target.files?.[0]
  if (file) selectedFile.value = file
}

function handleDrop(event) {
  dragging.value = false
  const file = event.dataTransfer.files?.[0]
  if (file) selectedFile.value = file
}

async function uploadFile() {
  if (!selectedFile.value) {
    showMessage('error', '请选择教案文件')
    return
  }
  const formData = new FormData()
  formData.append('file', selectedFile.value)
  uploading.value = true
  try {
    const data = await request('/api/files/upload', { method: 'POST', body: formData })
    selectedFile.value = null
    showMessage('success', `${data.fileName || '文件'} 上传成功`)
    pageState.page = 1
    await loadFiles()
    if (data?.fileId) await openDetail(data.fileId)
  } catch (error) {
    showMessage('error', error.message)
  } finally {
    uploading.value = false
  }
}

async function openDetail(fileOrId, navigate = true) {
  const id = typeof fileOrId === 'object' ? fileOrId.id : fileOrId
  selectedId.value = id
  try {
    detail.value = await request(`/api/files/${id}`)
    if (navigate) currentView.value = 'detail'
  } catch (error) {
    showMessage('error', error.message)
  }
}

async function refreshDetail(showError = true) {
  if (!selectedId.value) return
  try {
    detail.value = await request(`/api/files/${selectedId.value}`)
  } catch (error) {
    if (showError) showMessage('error', error.message)
  }
}

async function parseFile(fileOrId) {
  const file = typeof fileOrId === 'object' ? fileOrId : files.value.find((item) => item.id === fileOrId) || detail.value
  const id = typeof fileOrId === 'object' ? fileOrId.id : fileOrId
  const name = file?.originalName || detail.value?.originalName || '该文件'
  parsingTask.value = { id, name }
  try {
    await request(`/api/files/${id}/parse`, { method: 'POST' })
    showMessage('success', `${name} 解析完成，结果已更新`)
    selectedId.value = id
    await loadFiles()
    await openDetail(id, currentView.value !== 'parse')
    if (currentView.value !== 'detail') currentView.value = 'parse'
  } catch (error) {
    showMessage('error', error.message)
    await loadFiles()
  } finally {
    parsingTask.value = null
  }
}

function openPreview(file) {
  previewFile.value = file
}

function closePreview() {
  previewFile.value = null
}

function changePage(page) {
  if (page < 1 || (pageState.pages && page > pageState.pages)) return
  pageState.page = page
  loadFiles()
}

function changePageSize() {
  pageState.page = 1
  loadFiles()
}

function canParse(file) {
  return ['UPLOADED', 'FAILED'].includes(file?.status)
}

function validateRegisterForm() {
  if (!/^[A-Za-z0-9_]{4,20}$/.test(registerForm.username)) return '账号需为4-20位字母、数字或下划线'
  if (registerForm.password.length < 8 || registerForm.password.length > 32) return '密码长度需为8-32位'
  const cats = [/[a-z]/, /[A-Z]/, /\d/, /[^A-Za-z0-9]/].filter((reg) => reg.test(registerForm.password)).length
  if (cats < 3) return '密码需至少包含大写字母、小写字母、数字、特殊字符中的三类'
  if (registerForm.password !== registerForm.confirmPassword) return '两次输入的密码不一致'
  return ''
}

function statusText(status) {
  return { UPLOADED: '已上传', PARSING: '解析中', PARSED: '已解析', FAILED: '失败' }[status] || status || '-'
}

function formatBytes(bytes) {
  if (!Number.isFinite(Number(bytes))) return '-'
  const value = Number(bytes)
  if (value < 1024) return `${value} B`
  if (value < 1024 * 1024) return `${(value / 1024).toFixed(1)} KB`
  return `${(value / 1024 / 1024).toFixed(1)} MB`
}

function formatTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

function showMessage(type, text) {
  message.type = type
  message.text = text
  window.clearTimeout(showMessage.timer)
  showMessage.timer = window.setTimeout(() => { message.text = '' }, type === 'success' ? 3600 : 5200)
}

function readStoredUser() {
  try {
    return JSON.parse(localStorage.getItem('lesson_user') || 'null')
  } catch {
    return null
  }
}

const Toast = defineComponent({
  props: { message: { type: Object, required: true } },
  setup(props) {
    return () => props.message.text
      ? h('section', { class: ['notice', props.message.type] }, [
          props.message.type === 'success' ? h(CheckCircle2, { size: 18 }) : h(AlertCircle, { size: 18 }),
          h('span', props.message.text)
        ])
      : null
  }
})

const FileTable = defineComponent({
  props: {
    files: { type: Array, required: true },
    selectedId: { type: [String, Number], default: null },
    selectedDeleteIds: { type: Array, default: () => [] },
    compact: { type: Boolean, default: false },
    selectable: { type: Boolean, default: false }
  },
  emits: ['detail', 'preview', 'parse', 'delete', 'toggle-select', 'toggle-all'],
  setup(props, { emit }) {
    const allSelected = () => {
      const selectableIds = props.files.filter((file) => file.status !== 'PARSING').map((file) => file.id)
      return selectableIds.length > 0 && selectableIds.every((id) => props.selectedDeleteIds.includes(id))
    }
    return () => h('div', { class: 'table-wrap' }, [
      h('table', [
        h('thead', [h('tr', [
          props.selectable && h('th', [h('input', { type: 'checkbox', checked: allSelected(), onChange: () => emit('toggle-all') })]),
          h('th', '文件名'),
          h('th', '类型'),
          h('th', '大小'),
          !props.compact && h('th', '上传人'),
          h('th', '状态'),
          h('th', '操作')
        ].filter(Boolean))]),
        h('tbody', [
          props.files.length === 0
            ? h('tr', [h('td', { colspan: props.compact ? 5 : props.selectable ? 7 : 6, class: 'empty-cell' }, '暂无文件')])
            : props.files.map((file) => h('tr', { key: file.id, class: { selected: props.selectedId === file.id } }, [
                props.selectable && h('td', [
                  h('input', {
                    type: 'checkbox',
                    disabled: file.status === 'PARSING',
                    checked: props.selectedDeleteIds.includes(file.id),
                    onChange: () => emit('toggle-select', file.id)
                  })
                ]),
                h('td', [
                  h('button', { class: 'file-link', type: 'button', onClick: () => emit('detail', file.id) }, [h(FileText, { size: 16 }), h('span', file.originalName)]),
                  h('small', formatTime(file.uploadTime))
                ]),
                h('td', file.fileType),
                h('td', formatBytes(file.fileSize)),
                !props.compact && h('td', file.uploader),
                h('td', [h('span', { class: ['status-pill', file.status] }, statusText(file.status))]),
                h('td', { class: 'action-cell' }, [
                  h('button', { class: 'icon-button', type: 'button', title: '查看详情', onClick: () => emit('detail', file.id) }, [h(Eye, { size: 16 })]),
                  h('button', { class: 'icon-button', type: 'button', title: '预览文件', onClick: () => emit('preview', file) }, [h(FileSearch, { size: 16 })]),
                  h('button', { class: 'icon-button parse', type: 'button', title: '发起解析', disabled: !canParse(file), onClick: () => emit('parse', file) }, [h(WandSparkles, { size: 16 })]),
                  h('button', { class: 'icon-button danger', type: 'button', title: '删除文件', disabled: file.status === 'PARSING', onClick: () => emit('delete', file) }, [h(Trash2, { size: 16 })])
                ])
              ].filter(Boolean)))
        ])
      ])
    ])
  }
})

const Pager = defineComponent({
  props: { pageState: { type: Object, required: true } },
  emits: ['change'],
  setup(props, { emit }) {
    return () => h('div', { class: 'pager' }, [
      h('button', { type: 'button', disabled: props.pageState.page <= 1, onClick: () => emit('change', props.pageState.page - 1) }, [h(ChevronLeft, { size: 16 }), '上一页']),
      h('span', `${props.pageState.page} / ${props.pageState.pages || 1}`),
      h('button', { type: 'button', disabled: props.pageState.page >= props.pageState.pages, onClick: () => emit('change', props.pageState.page + 1) }, ['下一页', h(ChevronRight, { size: 16 })])
    ])
  }
})

const ParseResultCard = defineComponent({
  props: { detail: { type: Object, default: null } },
  setup(props) {
    return () => {
      if (!props.detail) return h('div', { class: 'empty-state compact' }, [h(FileSearch, { size: 32 }), h('span', '暂无选中文件')])
      const result = props.detail.parseResult
      if (!result) return h('div', { class: 'empty-state compact' }, [h(BarChart3, { size: 32 }), h('span', '尚未生成解析结果')])
      return h('div', { class: 'parse-result-card' }, [
        h('div', { class: 'result-title' }, [
          h('div', [h('span', { class: ['status-pill', result.status] }, statusText(result.status)), h('h4', result.title || '解析结果未生成标题')]),
          h('span', { class: 'mock-tag' }, result.isMock ? 'Mock AI' : result.modelName)
        ]),
        result.status === 'FAILED'
          ? h('div', { class: 'failure-box' }, result.failureReason || '解析失败')
          : h('div', { class: 'result-body' }, [
              h('div', { class: 'result-pair' }, [h('span', '年级'), h('strong', result.grade || '-')]),
              h('div', { class: 'result-pair' }, [h('span', '学科'), h('strong', result.subject || '-')]),
              h('div', { class: 'result-block' }, [h('span', '摘要'), h('p', result.summary || '-')]),
              h('div', { class: 'tag-group' }, (result.keywords || []).map((keyword) => h('span', { key: keyword }, keyword))),
              h('ol', { class: 'objective-list' }, (result.objectives || []).map((objective) => h('li', { key: objective }, objective))),
              h('div', { class: 'runtime' }, [h(Clock3, { size: 16 }), `耗时 ${result.durationMs || 0} ms · ${result.modelName || '-'}`])
            ])
      ])
    }
  }
})
</script>
