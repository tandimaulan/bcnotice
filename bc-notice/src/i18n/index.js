import { createI18n } from 'vue-i18n'

const statusTranslations = {
  Draft: { en: 'Draft', id: 'Draft', vi: 'Bản nháp', zh: '草稿' },
  Submitted: { en: 'Submitted', id: 'Dikirim', vi: 'Đã gửi', zh: '已提交' },
  Completed: { en: 'Completed', id: 'Selesai', vi: 'Hoàn tất', zh: '已完成' },
  Rejected: { en: 'Rejected', id: 'Ditolak', vi: 'Bị từ chối', zh: '已拒绝' },
  Validated: {
    en: 'Validated',
    id: 'Tervalidasi',
    vi: 'Đã xác thực',
    zh: '已验证',
  },
}

const bcTypeNameTranslations = {
  bc_23: {
    en: 'Import to Bonded Zone',
    id: 'Pemasukan ke TPB',
    vi: 'Nhập vào Khu vực DBKK',
    zh: '保税区进口',
  },
  bc_25: {
    en: 'Export from Bonded Zone',
    id: 'Pengeluaran dari TPB',
    vi: 'Xuất từ Khu vực DBKK',
    zh: '保税区出口',
  },
  bc_261: {
    en: 'Temporary Export',
    id: 'Pengeluaran sementara',
    vi: 'Xuất tạm thời',
    zh: '暂时出口',
  },
  bc_262: {
    en: 'Re-import',
    id: 'Pemasukan kembali',
    vi: 'Nhập lại',
    zh: '重新进口',
  },
  bc_27: {
    en: 'Transfer between Bonded Zones',
    id: 'Perpindahan antar TPB',
    vi: 'Chuyển giữa các Khu vực DBKK',
    zh: '保税区间调拨',
  },
  bc_30: {
    en: 'Export Notification',
    id: 'Pemberitahuan ekspor',
    vi: 'Thông báo xuất khẩu',
    zh: '出口通知',
  },
  bc_40: {
    en: 'Local Goods Import',
    id: 'Pemasukan barang lokal',
    vi: 'Nhập hàng nội địa',
    zh: '本地货物进口',
  },
  bc_41: {
    en: 'Local Goods Export',
    id: 'Pengeluaran barang lokal',
    vi: 'Xuất hàng nội địa',
    zh: '本地货物出口',
  },
}

const purposeTranslations = {
  'Penjualan Lokal': {
    en: 'Local Sale',
    id: 'Penjualan Lokal',
    vi: 'Bán nội địa',
    zh: '本地销售',
  },
  Ekspor: { en: 'Export', id: 'Ekspor', vi: 'Xuất khẩu', zh: '出口' },
  'Return Material': {
    en: 'Return Material',
    id: 'Retur Material',
    vi: 'Vật liệu trả lại',
    zh: '退回材料',
  },
}

const yesNoTranslations = {
  Yes: { en: 'Yes', id: 'Ya', vi: 'Có', zh: '是' },
  No: { en: 'No', id: 'Tidak', vi: 'Không', zh: '否' },
}

function pickTranslations(map) {
  return Object.fromEntries(
    Object.entries(map).flatMap(([key, value]) => [
      [`${key}_en`, value.en],
      [`${key}_id`, value.id],
      [`${key}_vi`, value.vi],
      [`${key}_zh`, value.zh],
    ]),
  )
}

const baseCommon = {
  language: { en: 'LANGUAGE', id: 'BAHASA', vi: 'NGÔN NGỮ', zh: '语言' },
  activeModule: {
    en: 'ACTIVE MODULE',
    id: 'MODUL AKTIF',
    vi: 'MÔ-ĐUN ĐANG DÙNG',
    zh: '当前模块',
  },
  selectModule: {
    en: 'SELECT MODULE',
    id: 'PILIH MODUL',
    vi: 'CHỌN MÔ-ĐUN',
    zh: '选择模块',
  },
  importSource: {
    en: 'IMPORT SOURCE',
    id: 'SUMBER IMPOR',
    vi: 'NGUỒN NHẬP',
    zh: '导入来源',
  },
  shipping: { en: 'Shipping', id: 'Pengiriman', vi: 'Xuất hàng', zh: '出货' },
  arrival: { en: 'Arrival', id: 'Kedatangan', vi: 'Nhập hàng', zh: '到货' },
  shippingNotice: {
    en: 'Shipping Notice',
    id: 'Pemberitahuan Pengiriman',
    vi: 'Thông báo xuất hàng',
    zh: '出货通知',
  },
  arrivalNotice: {
    en: 'Arrival Notice',
    id: 'Pemberitahuan Kedatangan',
    vi: 'Thông báo nhập hàng',
    zh: '到货通知',
  },
  outgoingNotification: {
    en: 'Outgoing customs notification',
    id: 'Pemberitahuan pabean barang keluar',
    vi: 'Thông báo hải quan hàng xuất',
    zh: '出口海关通知',
  },
  incomingNotification: {
    en: 'Incoming customs notification',
    id: 'Pemberitahuan pabean barang masuk',
    vi: 'Thông báo hải quan hàng nhập',
    zh: '进口海关通知',
  },
  refresh: { en: 'Refresh', id: 'Muat Ulang', vi: 'Làm mới', zh: '刷新' },
  search: { en: 'Search', id: 'Cari', vi: 'Tìm kiếm', zh: '搜索' },
  clear: { en: 'Clear', id: 'Bersihkan', vi: 'Xóa', zh: '清除' },
  filter: { en: 'Filter', id: 'Filter', vi: 'Bộ lọc', zh: '筛选' },
  importData: {
    en: 'Import Data',
    id: 'Impor Data',
    vi: 'Nhập dữ liệu',
    zh: '导入数据',
  },
  upload: { en: 'Upload', id: 'Unggah', vi: 'Tải lên', zh: '上传' },
  uploadInvoice: {
    en: 'Upload Invoice',
    id: 'Unggah Invoice',
    vi: 'Tải hóa đơn',
    zh: '上传发票',
  },
  transferExcel: {
    en: 'Transfer Excel',
    id: 'Transfer Excel',
    vi: 'Chuyển Excel',
    zh: '传输 Excel',
  },
  advanceSearch: {
    en: 'Advanced Search',
    id: 'Pencarian Lanjutan',
    vi: 'Tìm kiếm nâng cao',
    zh: '高级搜索',
  },
  exportData: {
    en: 'Export Data',
    id: 'Ekspor Data',
    vi: 'Xuất dữ liệu',
    zh: '导出数据',
  },
  exportExcel: {
    en: 'Export Excel',
    id: 'Ekspor Excel',
    vi: 'Xuất Excel',
    zh: '导出 Excel',
  },
  manualEntry: {
    en: 'Manual Entry',
    id: 'Input Manual',
    vi: 'Nhập thủ công',
    zh: '手动录入',
  },
  cancel: { en: 'Cancel', id: 'Batal', vi: 'Hủy', zh: '取消' },
  select: { en: 'Select', id: 'Pilih', vi: 'Chọn', zh: '选择' },
  close: { en: 'Close', id: 'Tutup', vi: 'Đóng', zh: '关闭' },
  save: { en: 'Save', id: 'Simpan', vi: 'Lưu', zh: '保存' },
  saveDraft: {
    en: 'Save Draft',
    id: 'Simpan Draf',
    vi: 'Lưu nháp',
    zh: '保存草稿',
  },
  submit: { en: 'Submit', id: 'Kirim', vi: 'Gửi', zh: '提交' },
  confirm: { en: 'Confirm', id: 'Konfirmasi', vi: 'Xác nhận', zh: '确认' },
  add: { en: 'Add', id: 'Tambah', vi: 'Thêm', zh: '添加' },
  addDetail: {
    en: 'Add Detail',
    id: 'Tambah Detail',
    vi: 'Thêm chi tiết',
    zh: '添加明细',
  },
  edit: { en: 'Edit', id: 'Ubah', vi: 'Sửa', zh: '编辑' },
  delete: { en: 'Delete', id: 'Hapus', vi: 'Xóa', zh: '删除' },
  collapse: { en: 'Collapse', id: 'Tutup Detail', vi: 'Thu gọn', zh: '收起' },
  modify: { en: 'Modify', id: 'Ubah', vi: 'Chỉnh sửa', zh: '修改' },
  profileSettings: {
    en: 'Profile Settings',
    id: 'Pengaturan Profil',
    vi: 'Cài đặt hồ sơ',
    zh: '个人设置',
  },
  signOut: { en: 'Sign Out', id: 'Keluar', vi: 'Đăng xuất', zh: '退出登录' },
  privacyPolicy: {
    en: 'Privacy Policy',
    id: 'Kebijakan Privasi',
    vi: 'Chính sách bảo mật',
    zh: '隐私政策',
  },
  termsConditions: {
    en: 'Terms & Conditions',
    id: 'Syarat & Ketentuan',
    vi: 'Điều khoản & Điều kiện',
    zh: '条款与条件',
  },
  helpCenter: {
    en: 'Help Center',
    id: 'Pusat Bantuan',
    vi: 'Trung tâm trợ giúp',
    zh: '帮助中心',
  },
  all: { en: 'All', id: 'Semua', vi: 'Tất cả', zh: '全部' },
  allField: {
    en: 'All {field}',
    id: 'Semua {field}',
    vi: 'Tất cả {field}',
    zh: '全部{field}',
  },
  selectField: {
    en: 'Select {field}',
    id: 'Pilih {field}',
    vi: 'Chọn {field}',
    zh: '选择{field}',
  },
  enterField: {
    en: 'Enter {field}',
    id: 'Masukkan {field}',
    vi: 'Nhập {field}',
    zh: '输入{field}',
  },
  records: {
    en: '{count} records',
    id: '{count} data',
    vi: '{count} bản ghi',
    zh: '{count} 条记录',
  },
  showing: {
    en: 'Showing 1–{count} of {total}',
    id: 'Menampilkan 1–{count} dari {total}',
    vi: 'Hiển thị 1–{count} trên {total}',
    zh: '显示 1–{count}，共 {total} 条',
  },
  noDataLoaded: {
    en: 'No data loaded',
    id: 'Belum ada data',
    vi: 'Chưa tải dữ liệu',
    zh: '尚未加载数据',
  },
  noRecords: {
    en: 'No records yet',
    id: 'Belum ada data',
    vi: 'Chưa có dữ liệu',
    zh: '暂无记录',
  },
  searchResult: {
    en: 'Search Result',
    id: 'Hasil Pencarian',
    vi: 'Kết quả tìm kiếm',
    zh: '搜索结果',
  },
  recordsFound: {
    en: '{count} records found',
    id: '{count} data ditemukan',
    vi: 'Tìm thấy {count} bản ghi',
    zh: '找到 {count} 条记录',
  },
  useFilters: {
    en: 'Use the filters above to find data',
    id: 'Gunakan filter di atas untuk mencari data',
    vi: 'Dùng bộ lọc phía trên để tìm dữ liệu',
    zh: '使用上方筛选条件查找数据',
  },
  noYes: { en: 'No / Yes', id: 'Tidak / Ya', vi: 'Không / Có', zh: '否 / 是' },
  readOnlyInfo: {
    en: 'Read-only supporting information.',
    id: 'Informasi pendukung hanya dapat dilihat.',
    vi: 'Thông tin hỗ trợ chỉ đọc.',
    zh: '只读辅助信息。',
  },
  supportingInfo: {
    en: 'Supporting data associated with this notification.',
    id: 'Data pendukung yang terkait dengan pemberitahuan ini.',
    vi: 'Dữ liệu hỗ trợ liên quan đến thông báo này.',
    zh: '与此通知相关的辅助数据。',
  },
  version: { en: 'Version 1', id: 'Versi 1', vi: 'Phiên bản 1', zh: '版本 1' },
  today: { en: 'Today', id: 'Hari ini', vi: 'Hôm nay', zh: '今天' },
}

const baseApp = {
  systemName: {
    en: 'BC Notification System',
    id: 'Sistem Pemberitahuan BC',
    vi: 'Hệ thống thông báo BC',
    zh: 'BC 通知系统',
  },
  noNotifications: {
    en: 'No new notifications',
    id: 'Tidak ada notifikasi baru',
    vi: 'Không có thông báo mới',
    zh: '没有新通知',
  },
  languageChanged: {
    en: 'Language changed to {language}',
    id: 'Bahasa diubah ke {language}',
    vi: 'Đã đổi ngôn ngữ sang {language}',
    zh: '语言已切换为{language}',
  },
  bcStaff: { en: 'BC Staff', id: 'Staf BC', vi: 'Nhân viên BC', zh: 'BC 职员' },
}

const baseAuth = {
  secureWorkspace: {
    en: 'SECURE CUSTOMS WORKSPACE',
    id: 'WORKSPACE PABEAN AMAN',
    vi: 'KHÔNG GIAN HẢI QUAN AN TOÀN',
    zh: '安全海关工作区',
  },
  welcomeTitle: {
    en: 'One controlled entry to every customs notice.',
    id: 'Satu akses terkontrol untuk seluruh pemberitahuan pabean.',
    vi: 'Một lối vào được kiểm soát cho mọi thông báo hải quan.',
    zh: '统一受控访问所有海关通知。',
  },
  welcomeDescription: {
    en: 'Review, prepare, and submit BC documents from a session protected by rotating tokens.',
    id: 'Tinjau, siapkan, dan kirim dokumen BC dari sesi yang dilindungi token berotasi.',
    vi: 'Xem xét, chuẩn bị và gửi chứng từ BC trong phiên được bảo vệ.',
    zh: '在轮换令牌保护的会话中审核、准备并提交 BC 文件。',
  },
  signIn: { en: 'Sign in', id: 'Masuk', vi: 'Đăng nhập', zh: '登录' },
  signInHint: {
    en: 'Use your registered username or email.',
    id: 'Gunakan username atau email yang terdaftar.',
    vi: 'Dùng tên người dùng hoặc email đã đăng ký.',
    zh: '使用已注册的用户名或邮箱。',
  },
  usernameOrEmail: {
    en: 'Username or email',
    id: 'Username atau email',
    vi: 'Tên người dùng hoặc email',
    zh: '用户名或邮箱',
  },
  email: { en: 'Email', id: 'Email', vi: 'Email', zh: '邮箱' },
  password: { en: 'Password', id: 'Password', vi: 'Mật khẩu', zh: '密码' },
  currentPassword: {
    en: 'Current password',
    id: 'Password lama',
    vi: 'Mật khẩu hiện tại',
    zh: '当前密码',
  },
  newPassword: {
    en: 'New password',
    id: 'Password baru',
    vi: 'Mật khẩu mới',
    zh: '新密码',
  },
  confirmPassword: {
    en: 'Confirm password',
    id: 'Konfirmasi password',
    vi: 'Xác nhận mật khẩu',
    zh: '确认密码',
  },
  signingIn: {
    en: 'Signing in...',
    id: 'Sedang masuk...',
    vi: 'Đang đăng nhập...',
    zh: '正在登录...',
  },
  forgotPassword: {
    en: 'Forgot password?',
    id: 'Lupa password?',
    vi: 'Quên mật khẩu?',
    zh: '忘记密码？',
  },
  forgotHint: {
    en: 'Enter your account email to create a reset request.',
    id: 'Masukkan email akun untuk membuat permintaan reset.',
    vi: 'Nhập email tài khoản để tạo yêu cầu đặt lại.',
    zh: '输入账户邮箱创建重置请求。',
  },
  requestReset: {
    en: 'Request reset',
    id: 'Minta reset',
    vi: 'Yêu cầu đặt lại',
    zh: '请求重置',
  },
  resetPassword: {
    en: 'Reset password',
    id: 'Reset password',
    vi: 'Đặt lại mật khẩu',
    zh: '重置密码',
  },
  resetHint: {
    en: 'Choose a new password with at least 8 characters.',
    id: 'Pilih password baru minimal 8 karakter.',
    vi: 'Chọn mật khẩu mới có ít nhất 8 ký tự.',
    zh: '选择至少 8 个字符的新密码。',
  },
  resetToken: {
    en: 'Reset token',
    id: 'Token reset',
    vi: 'Mã đặt lại',
    zh: '重置令牌',
  },
  processing: {
    en: 'Processing...',
    id: 'Memproses...',
    vi: 'Đang xử lý...',
    zh: '处理中...',
  },
  backToLogin: {
    en: 'Back to sign in',
    id: 'Kembali ke login',
    vi: 'Quay lại đăng nhập',
    zh: '返回登录',
  },
  requiredCredentials: {
    en: 'Username/email and password are required.',
    id: 'Username/email dan password wajib diisi.',
    vi: 'Tên người dùng/email và mật khẩu là bắt buộc.',
    zh: '用户名/邮箱和密码为必填项。',
  },
  passwordMismatch: {
    en: 'Password confirmation does not match.',
    id: 'Konfirmasi password tidak sama.',
    vi: 'Xác nhận mật khẩu không khớp.',
    zh: '两次密码不一致。',
  },
  resetComplete: {
    en: 'Password reset. Sign in with your new password.',
    id: 'Password berhasil direset. Masuk dengan password baru.',
    vi: 'Đã đặt lại mật khẩu. Hãy đăng nhập bằng mật khẩu mới.',
    zh: '密码已重置，请使用新密码登录。',
  },
  signedOut: {
    en: 'You have signed out.',
    id: 'Anda telah keluar.',
    vi: 'Bạn đã đăng xuất.',
    zh: '您已退出登录。',
  },
  loadingSession: {
    en: 'Restoring secure session...',
    id: 'Memulihkan sesi aman...',
    vi: 'Đang khôi phục phiên an toàn...',
    zh: '正在恢复安全会话...',
  },
  debugProbe: {
    en: 'Debug probe',
    id: 'Probe debug',
    vi: 'Probe gỡ lỗi',
    zh: '调试探测',
  },
}

const baseProfile = {
  title: {
    en: 'Profile settings',
    id: 'Pengaturan profil',
    vi: 'Cài đặt hồ sơ',
    zh: '个人设置',
  },
  subtitle: {
    en: 'Keep your account identity up to date.',
    id: 'Perbarui identitas akun Anda.',
    vi: 'Cập nhật thông tin tài khoản.',
    zh: '保持账户信息最新。',
  },
  username: {
    en: 'Username',
    id: 'Username',
    vi: 'Tên người dùng',
    zh: '用户名',
  },
  fullName: {
    en: 'Full name',
    id: 'Nama lengkap',
    vi: 'Họ và tên',
    zh: '姓名',
  },
  changePassword: {
    en: 'Change password',
    id: 'Ubah password',
    vi: 'Đổi mật khẩu',
    zh: '修改密码',
  },
  passwordHint: {
    en: 'Changing your password signs out every active session.',
    id: 'Mengubah password akan mengakhiri seluruh sesi aktif.',
    vi: 'Đổi mật khẩu sẽ đăng xuất mọi phiên đang hoạt động.',
    zh: '修改密码将退出所有活动会话。',
  },
  updatePassword: {
    en: 'Update password',
    id: 'Perbarui password',
    vi: 'Cập nhật mật khẩu',
    zh: '更新密码',
  },
  saving: {
    en: 'Saving...',
    id: 'Menyimpan...',
    vi: 'Đang lưu...',
    zh: '保存中...',
  },
  saved: {
    en: 'Profile updated.',
    id: 'Profil berhasil diperbarui.',
    vi: 'Đã cập nhật hồ sơ.',
    zh: '个人资料已更新。',
  },
  passwordChanged: {
    en: 'Password changed. Please sign in again.',
    id: 'Password diubah. Silakan masuk kembali.',
    vi: 'Đã đổi mật khẩu. Vui lòng đăng nhập lại.',
    zh: '密码已修改，请重新登录。',
  },
}

const baseShipping = {
  eyebrow: {
    en: 'CUSTOMS OUTBOUND',
    id: 'PABEAN KELUAR',
    vi: 'HẢI QUAN XUẤT',
    zh: '出口海关',
  },
  description: {
    en: 'Manage customs notifications for outgoing goods.',
    id: 'Kelola pemberitahuan pabean untuk barang keluar.',
    vi: 'Quản lý thông báo hải quan cho hàng xuất.',
    zh: '管理出境货物的海关通知。',
  },
  newNotice: {
    en: 'SKEP Entry',
    id: 'Pemberitahuan Pengiriman Baru',
    vi: 'Thông báo xuất hàng mới',
    zh: '新建出货通知',
  },
  listTitle: {
    en: 'Shipping Notice List',
    id: 'Daftar Pemberitahuan Pengiriman',
    vi: 'Danh sách thông báo xuất hàng',
    zh: '出货通知列表',
  },
  listHint: {
    en: 'Click any row to view complete details.',
    id: 'Klik baris untuk melihat detail lengkap.',
    vi: 'Nhấp vào một dòng để xem đầy đủ chi tiết.',
    zh: '点击任意行查看完整详情。',
  },
  hideFilters: {
    en: 'Hide Filters',
    id: 'Sembunyikan Filter',
    vi: 'Ẩn bộ lọc',
    zh: '隐藏筛选',
  },
  showFilters: {
    en: 'Show Filters',
    id: 'Tampilkan Filter',
    vi: 'Hiện bộ lọc',
    zh: '显示筛选',
  },
  quickSearch: {
    en: 'Quick search...',
    id: 'Pencarian cepat...',
    vi: 'Tìm nhanh...',
    zh: '快速搜索...',
  },
  invoiceNumber: {
    en: 'Invoice number',
    id: 'Nomor invoice',
    vi: 'Số hóa đơn',
    zh: '发票编号',
  },
  skepNumber: {
    en: 'SKEP number',
    id: 'Nomor SKEP',
    vi: 'Số SKEP',
    zh: 'SKEP 编号',
  },
  formNumber: {
    en: 'Form number',
    id: 'Nomor formulir',
    vi: 'Số biểu mẫu',
    zh: '表单编号',
  },
  refreshed: {
    en: 'Shipping data refreshed',
    id: 'Data pengiriman dimuat ulang',
    vi: 'Đã làm mới dữ liệu xuất hàng',
    zh: '出货数据已刷新',
  },
  imported: {
    en: 'Data imported successfully',
    id: 'Data berhasil diimpor',
    vi: 'Nhập dữ liệu thành công',
    zh: '数据导入成功',
  },
  saved: {
    en: 'Shipping notice saved',
    id: 'Pemberitahuan pengiriman disimpan',
    vi: 'Đã lưu thông báo xuất hàng',
    zh: '出货通知已保存',
  },
  exportPrepared: {
    en: 'Excel export prepared',
    id: 'Ekspor Excel telah disiapkan',
    vi: 'Đã chuẩn bị xuất Excel',
    zh: 'Excel 导出已准备',
  },
  detailTitle: {
    en: 'Shipping Notice Detail',
    id: 'Detail Pemberitahuan Pengiriman',
    vi: 'Chi tiết thông báo xuất hàng',
    zh: '出货通知详情',
  },
  headDetails: {
    en: 'Header Details',
    id: 'Detail Header',
    vi: 'Chi tiết đầu mục',
    zh: '头部详情',
  },
  exportTitle: {
    en: 'Export Shipping Notice to Excel',
    id: 'Ekspor Pemberitahuan Pengiriman ke Excel',
    vi: 'Xuất thông báo xuất hàng sang Excel',
    zh: '导出出货通知到 Excel',
  },
  exportSubtitle: {
    en: 'Define the data range and review records before export.',
    id: 'Tentukan rentang data dan tinjau data sebelum diekspor.',
    vi: 'Xác định phạm vi và xem lại dữ liệu trước khi xuất.',
    zh: '设置数据范围并在导出前查看记录。',
  },
  exportPreview: {
    en: 'Search to preview export data',
    id: 'Cari untuk melihat pratinjau data ekspor',
    vi: 'Tìm kiếm để xem trước dữ liệu xuất',
    zh: '搜索以预览导出数据',
  },
  sapDeliveryNote: {
    en: 'Delivery Note',
    id: 'Nota Pengiriman',
    vi: 'Phiếu giao hàng',
    zh: '交货单',
  },
  returnPurchaseOrder: {
    en: 'Return purchase order',
    id: 'Retur purchase order',
    vi: 'Đơn mua hàng trả lại',
    zh: '退货采购订单',
  },
  materialSubcontract: {
    en: 'Material subcontract',
    id: 'Subkontrak material',
    vi: 'Gia công vật liệu',
    zh: '材料外加工',
  },
  workInProcess: {
    en: 'Work in process',
    id: 'Barang dalam proses',
    vi: 'Sản phẩm dở dang',
    zh: '在制品',
  },
  exGoDate: {
    en: 'Ex Go - Date',
    id: 'Ex Go - Tanggal',
    vi: 'Ex Go - Ngày',
    zh: 'Ex Go - 日期',
  },
  invoiceDateOpt: {
    en: 'Invoice Date',
    id: 'Tanggal Invoice',
    vi: 'Ngày hóa đơn',
    zh: '发票日期',
  },
  createDateOpt: {
    en: 'Create Date',
    id: 'Tanggal Dibuat',
    vi: 'Ngày tạo',
    zh: '创建日期',
  },
}

const baseArrival = {
  eyebrow: {
    en: 'CUSTOMS INBOUND',
    id: 'PABEAN MASUK',
    vi: 'HẢI QUAN NHẬP',
    zh: '进口海关',
  },
  description: {
    en: 'Manage customs notifications for incoming goods.',
    id: 'Kelola pemberitahuan pabean untuk barang masuk.',
    vi: 'Quản lý thông báo hải quan cho hàng nhập.',
    zh: '管理入境货物的海关通知。',
  },
  documentList: {
    en: 'Document List',
    id: 'Daftar Dokumen',
    vi: 'Danh sách chứng từ',
    zh: '文件列表',
  },
  groupedByDate: {
    en: 'Grouped by arrival date',
    id: 'Dikelompokkan berdasarkan tanggal kedatangan',
    vi: 'Nhóm theo ngày đến',
    zh: '按到货日期分组',
  },
  findDocument: {
    en: 'Find document...',
    id: 'Cari dokumen...',
    vi: 'Tìm chứng từ...',
    zh: '查找文件...',
  },
  july: { en: 'July', id: 'Juli', vi: 'Tháng 7', zh: '七月' },
  listTitle: {
    en: 'Arrival List',
    id: 'Daftar Kedatangan',
    vi: 'Danh sách hàng đến',
    zh: '到货列表',
  },
  incomingDocuments: {
    en: 'Incoming shipment documents',
    id: 'Dokumen pengiriman masuk',
    vi: 'Chứng từ lô hàng nhập',
    zh: '入境运输文件',
  },
  searchPlaceholder: {
    en: 'ASN, Invoice, BL/AWB...',
    id: 'ASN, Invoice, BL/AWB...',
    vi: 'ASN, Hóa đơn, BL/AWB...',
    zh: 'ASN、发票、BL/AWB...',
  },
  itemDetails: {
    en: 'Arrival Item Details',
    id: 'Detail Barang Kedatangan',
    vi: 'Chi tiết mặt hàng đến',
    zh: '到货项目详情',
  },
  lineItem: {
    en: '{count} line item',
    id: '{count} baris barang',
    vi: '{count} dòng hàng',
    zh: '{count} 个项目',
  },
  refreshed: {
    en: 'Arrival data refreshed',
    id: 'Data kedatangan dimuat ulang',
    vi: 'Đã làm mới dữ liệu hàng đến',
    zh: '到货数据已刷新',
  },
  imported: {
    en: 'Arrival data imported',
    id: 'Data kedatangan berhasil diimpor',
    vi: 'Đã nhập dữ liệu hàng đến',
    zh: '到货数据已导入',
  },
  uploaded: {
    en: 'Invoice uploaded successfully',
    id: 'Invoice berhasil diunggah',
    vi: 'Tải hóa đơn thành công',
    zh: '发票上传成功',
  },
  exported: {
    en: 'Arrival Excel exported',
    id: 'Excel kedatangan berhasil diekspor',
    vi: 'Đã xuất Excel hàng đến',
    zh: '到货 Excel 已导出',
  },
  filtersApplied: {
    en: 'Advanced filters applied',
    id: 'Filter lanjutan diterapkan',
    vi: 'Đã áp dụng bộ lọc nâng cao',
    zh: '高级筛选已应用',
  },
  uploadSubtitle: {
    en: 'Upload a PDF, Excel, JPG, or PNG invoice file.',
    id: 'Unggah file invoice PDF, Excel, JPG, atau PNG.',
    vi: 'Tải lên hóa đơn PDF, Excel, JPG hoặc PNG.',
    zh: '上传 PDF、Excel、JPG 或 PNG 发票文件。',
  },
  dropInvoice: {
    en: 'Drop invoice here or browse',
    id: 'Taruh invoice di sini atau pilih file',
    vi: 'Thả hóa đơn vào đây hoặc chọn tệp',
    zh: '将发票拖到此处或浏览文件',
  },
  maxFileSize: {
    en: 'PDF, XLSX, JPG, PNG · Maximum 10 MB',
    id: 'PDF, XLSX, JPG, PNG · Maksimum 10 MB',
    vi: 'PDF, XLSX, JPG, PNG · Tối đa 10 MB',
    zh: 'PDF、XLSX、JPG、PNG · 最大 10 MB',
  },
  extensionValidation: {
    en: 'Extension validation',
    id: 'Validasi ekstensi',
    vi: 'Kiểm tra phần mở rộng',
    zh: '扩展名验证',
  },
  duplicateCheck: {
    en: 'Duplicate invoice check',
    id: 'Pemeriksaan invoice duplikat',
    vi: 'Kiểm tra hóa đơn trùng',
    zh: '重复发票检查',
  },
  fileSizeValidation: {
    en: 'Maximum file size validation',
    id: 'Validasi ukuran file maksimum',
    vi: 'Kiểm tra dung lượng tối đa',
    zh: '最大文件大小验证',
  },
  transferSubtitle: {
    en: 'Search arrival items and export the result.',
    id: 'Cari barang kedatangan dan ekspor hasilnya.',
    vi: 'Tìm mặt hàng đến và xuất kết quả.',
    zh: '搜索到货项目并导出结果。',
  },
  advanceSubtitle: {
    en: 'Use detailed criteria to locate arrival documents.',
    id: 'Gunakan kriteria rinci untuk mencari dokumen kedatangan.',
    vi: 'Dùng tiêu chí chi tiết để tìm chứng từ hàng đến.',
    zh: '使用详细条件查找到货文件。',
  },
  advanceShippingNotice: {
    en: 'Advance shipping notice',
    id: 'Pemberitahuan pengiriman awal',
    vi: 'Thông báo giao hàng trước',
    zh: '预先发货通知',
  },
  deliveryReturn: {
    en: 'Delivery return',
    id: 'Retur pengiriman',
    vi: 'Hàng giao trả lại',
    zh: '交货退回',
  },
  stockTransferOrder: {
    en: 'Stock transfer order',
    id: 'Perintah transfer stok',
    vi: 'Lệnh chuyển kho',
    zh: '库存转储单',
  },
  serpSource: {
    en: 'SERP source',
    id: 'Sumber SERP',
    vi: 'Nguồn SERP',
    zh: 'SERP 来源',
  },
}

const baseForm = {
  manualTitle: {
    en: 'Manual Shipping Notice',
    id: 'Pemberitahuan Pengiriman Manual',
    vi: 'Thông báo xuất hàng thủ công',
    zh: '手动出货通知',
  },
  manualSubtitle: {
    en: 'Enter all shipping notification data manually without SKEP selection.',
    id: 'Masukkan seluruh data pemberitahuan pengiriman secara manual tanpa memilih SKEP.',
    vi: 'Nhập thủ công toàn bộ dữ liệu thông báo mà không cần chọn SKEP.',
    zh: '无需选择 SKEP，手动输入所有出货通知数据。',
  },
  newSubtitle: {
    en: 'Complete the header and supporting information.',
    id: 'Lengkapi informasi header dan data pendukung.',
    vi: 'Hoàn tất thông tin đầu mục và dữ liệu hỗ trợ.',
    zh: '填写头部信息和辅助信息。',
  },
  shippingData: {
    en: 'Shipping Data',
    id: 'Data Pengiriman',
    vi: 'Dữ liệu xuất hàng',
    zh: '出货数据',
  },
  searchSkep: {
    en: 'Search SKEP Data',
    id: 'Cari Data SKEP',
    vi: 'Tìm dữ liệu SKEP',
    zh: '搜索 SKEP 数据',
  },
  manualHint: {
    en: 'No SKEP search is required. Complete all fields directly.',
    id: 'Pencarian SKEP tidak diperlukan. Lengkapi semua field secara langsung.',
    vi: 'Không cần tìm SKEP. Hãy điền trực tiếp tất cả trường.',
    zh: '无需搜索 SKEP，请直接填写所有字段。',
  },
  headerInfo: {
    en: 'Header Information',
    id: 'Informasi Header',
    vi: 'Thông tin đầu mục',
    zh: '头部信息',
  },
  productionWaste: {
    en: 'Production Waste / Packing Material Waste',
    id: 'Limbah Produksi / Limbah Material Kemasan',
    vi: 'Phế liệu sản xuất / Phế liệu bao bì',
    zh: '生产废料 / 包装材料废料',
  },
  goodsDetail: {
    en: 'Goods Details',
    id: 'Detail Barang',
    vi: 'Chi tiết hàng hóa',
    zh: '货物明细',
  },
  editableHint: {
    en: 'Each added item remains editable until the notice is saved.',
    id: 'Setiap barang tetap dapat diubah sampai pemberitahuan disimpan.',
    vi: 'Mỗi mặt hàng vẫn có thể sửa cho đến khi lưu thông báo.',
    zh: '每个项目在通知保存前均可编辑。',
  },
  addMaterialsHint: {
    en: 'Add one or more materials for this notice.',
    id: 'Tambahkan satu atau beberapa material untuk pemberitahuan ini.',
    vi: 'Thêm một hoặc nhiều vật liệu cho thông báo này.',
    zh: '为此通知添加一个或多个材料。',
  },
  totalQuantity: {
    en: 'Total Quantity',
    id: 'Total Jumlah Satuan',
    vi: 'Tổng số lượng',
    zh: '总数量',
  },
  totalAmount: {
    en: 'Total Amount',
    id: 'Total Nilai',
    vi: 'Tổng giá trị',
    zh: '总金额',
  },
  totalNet: {
    en: 'Total Net Weight',
    id: 'Total Berat Bersih',
    vi: 'Tổng trọng lượng tịnh',
    zh: '总净重',
  },
  noMaterial: {
    en: 'No material added',
    id: 'Belum ada material',
    vi: 'Chưa thêm vật liệu',
    zh: '尚未添加材料',
  },
  manualEmptyHint: {
    en: 'Click Add Detail to display the manual goods fields.',
    id: 'Klik Tambah Detail untuk menampilkan field barang manual.',
    vi: 'Nhấp Thêm chi tiết để hiển thị trường hàng hóa thủ công.',
    zh: '点击添加明细以显示手动货物字段。',
  },
  skepEmptyHint: {
    en: 'Search SKEP material and add it to this notification.',
    id: 'Cari material SKEP dan tambahkan ke pemberitahuan ini.',
    vi: 'Tìm vật liệu SKEP và thêm vào thông báo này.',
    zh: '搜索 SKEP 材料并添加到此通知。',
  },
  goodsNumber: {
    en: 'Goods Detail #{number}',
    id: 'Detail Barang #{number}',
    vi: 'Chi tiết hàng #{number}',
    zh: '货物明细 #{number}',
  },
  newMaterial: {
    en: 'New material',
    id: 'Material baru',
    vi: 'Vật liệu mới',
    zh: '新材料',
  },
  notCompleted: {
    en: 'Not completed',
    id: 'Belum lengkap',
    vi: 'Chưa hoàn tất',
    zh: '未完成',
  },
  overFourYears: {
    en: 'Period > 4 Years',
    id: 'Jangka Waktu > 4 Tahun',
    vi: 'Thời hạn > 4 năm',
    zh: '期限 > 4 年',
  },
  submitNotice: {
    en: 'Submit Shipping Notice',
    id: 'Kirim Pemberitahuan Pengiriman',
    vi: 'Gửi thông báo xuất hàng',
    zh: '提交出货通知',
  },
}

const baseWorkspace = {
  eyebrow: {
    en: 'CUSTOMS NOTICE MANAGEMENT',
    id: 'MANAJEMEN PEMBERITAHUAN PABEAN',
    vi: 'QUẢN LÝ THÔNG BÁO HẢI QUAN',
    zh: '海关通知管理',
  },
  shippingTitle: {
    en: 'Shipping Notice',
    id: 'Shipping Notice',
    vi: 'Thông báo xuất hàng',
    zh: '出货通知',
  },
  arrivalTitle: {
    en: 'Arrival Notice',
    id: 'Arrival Notice',
    vi: 'Thông báo nhập hàng',
    zh: '到货通知',
  },
  shippingDesc: {
    en: 'Manage customs notifications for outgoing goods and documents.',
    id: 'Kelola pemberitahuan pengeluaran barang dan dokumen pabean.',
    vi: 'Quản lý thông báo xuất hàng và chứng từ hải quan.',
    zh: '管理出境货物的海关通知与文件。',
  },
  arrivalDesc: {
    en: 'Manage arrival notifications and incoming goods.',
    id: 'Kelola pemberitahuan kedatangan dan pemasukan barang.',
    vi: 'Quản lý thông báo nhập hàng và hàng vào.',
    zh: '管理到货通知与入境货物。',
  },
  refreshData: {
    en: 'Data refreshed',
    id: 'Data berhasil diperbarui',
    vi: 'Đã làm mới dữ liệu',
    zh: '数据已刷新',
  },
  templatePreparing: {
    en: 'Excel template is being prepared',
    id: 'Template Excel sedang disiapkan',
    vi: 'Đang chuẩn bị mẫu Excel',
    zh: '正在准备 Excel 模板',
  },
  createNotice: {
    en: 'Create Notice',
    id: 'Buat Notice',
    vi: 'Tạo thông báo',
    zh: '新建通知',
  },
  refreshBtn: { en: 'Refresh', id: 'Perbarui', vi: 'Làm mới', zh: '刷新' },
  templateBtn: { en: 'Template', id: 'Template', vi: 'Mẫu', zh: '模板' },
  statsTotal: {
    en: 'Total Notice',
    id: 'Total Notice',
    vi: 'Tổng thông báo',
    zh: '通知总数',
  },
  statsTotalHint: {
    en: 'In current view',
    id: 'Dalam tampilan saat ini',
    vi: 'Trong chế độ xem hiện tại',
    zh: '当前视图中',
  },
  statsDraft: { en: 'Draft', id: 'Draft', vi: 'Bản nháp', zh: '草稿' },
  statsDraftHint: {
    en: 'Need to be completed',
    id: 'Perlu dilengkapi',
    vi: 'Cần bổ sung',
    zh: '需要完善',
  },
  statsProcess: {
    en: 'In Process',
    id: 'Dalam Proses',
    vi: 'Đang xử lý',
    zh: '处理中',
  },
  statsProcessHint: {
    en: 'Waiting for CEISA response',
    id: 'Menunggu respons CEISA',
    vi: 'Đang chờ phản hồi CEISA',
    zh: '等待 CEISA 响应',
  },
  statsDone: { en: 'Completed', id: 'Selesai', vi: 'Hoàn tất', zh: '已完成' },
  statsDoneHint: {
    en: 'Documents validated',
    id: 'Dokumen tervalidasi',
    vi: 'Chứng từ đã xác thực',
    zh: '文件已验证',
  },
  listShippingTitle: {
    en: 'Shipping Notice List',
    id: 'Daftar Shipping Notice',
    vi: 'Danh sách thông báo xuất hàng',
    zh: '出货通知列表',
  },
  listArrivalTitle: {
    en: 'Arrival Notice List',
    id: 'Daftar Arrival Notice',
    vi: 'Danh sách thông báo nhập hàng',
    zh: '到货通知列表',
  },
  listHint: {
    en: 'All relevant BC types are managed from a single workspace.',
    id: 'Semua tipe BC yang relevan dikelola dari satu workspace.',
    vi: 'Tất cả loại BC liên quan được quản lý từ một workspace.',
    zh: '所有相关 BC 类型均可从一个工作区统一管理。',
  },
  viewList: { en: 'List', id: 'Daftar', vi: 'Danh sách', zh: '列表' },
  viewCompact: { en: 'Compact', id: 'Ringkas', vi: 'Thu gọn', zh: '紧凑' },
  searchPlaceholder: {
    en: 'Search form no, partner, invoice, or aju...',
    id: 'Cari nomor form, partner, invoice, atau aju...',
    vi: 'Tìm số biểu mẫu, đối tác, hóa đơn hoặc aju...',
    zh: '搜索表单号、合作伙伴、发票或 aju...',
  },
  allBcType: {
    en: 'All BC Types',
    id: 'Semua Tipe BC',
    vi: 'Tất cả loại BC',
    zh: '所有 BC 类型',
  },
  allStatus: {
    en: 'All Status',
    id: 'Semua Status',
    vi: 'Tất cả trạng thái',
    zh: '所有状态',
  },
  reset: { en: 'Reset', id: 'Reset', vi: 'Đặt lại', zh: '重置' },
  thFormNo: {
    en: 'Form Number',
    id: 'Nomor Form',
    vi: 'Số biểu mẫu',
    zh: '表单号',
  },
  thBcType: { en: 'BC Type', id: 'Tipe BC', vi: 'Loại BC', zh: 'BC 类型' },
  thPartner: {
    en: 'Partner / Entity',
    id: 'Mitra / Entitas',
    vi: 'Đối tác / Thực thể',
    zh: '合作伙伴 / 实体',
  },
  thInvoice: { en: 'Invoice', id: 'Invoice', vi: 'Hóa đơn', zh: '发票' },
  thValue: {
    en: 'Document Value',
    id: 'Nilai Dokumen',
    vi: 'Giá trị chứng từ',
    zh: '文件价值',
  },
  thItems: { en: 'Items', id: 'Barang', vi: 'Hàng hóa', zh: '货物' },
  thAju: { en: 'AJU Number', id: 'Nomor Aju', vi: 'Số Aju', zh: 'AJU 编号' },
  thStatus: { en: 'Status', id: 'Status', vi: 'Trạng thái', zh: '状态' },
  thUpdated: {
    en: 'Updated',
    id: 'Diperbarui',
    vi: 'Cập nhật',
    zh: '更新时间',
  },
  thActions: { en: 'Actions', id: 'Aksi', vi: 'Hành động', zh: '操作' },
  npwpVerified: {
    en: 'NPWP verified',
    id: 'NPWP terverifikasi',
    vi: 'Đã xác minh NPWP',
    zh: 'NPWP 已验证',
  },
  itemsCount: {
    en: '{count} items',
    id: '{count} item',
    vi: '{count} mục',
    zh: '{count} 项',
  },
  noMatches: {
    en: 'No notice matches the filters.',
    id: 'Tidak ada notice yang cocok dengan filter.',
    vi: 'Không có thông báo nào khớp với bộ lọc.',
    zh: '没有符合筛选条件的通知。',
  },
  showingCount: {
    en: 'Showing {count} records',
    id: 'Menampilkan {count} data',
    vi: 'Hiển thị {count} bản ghi',
    zh: '显示 {count} 条记录',
  },
  pageOf: {
    en: 'Page {current} of {total}',
    id: 'Halaman {current} dari {total}',
    vi: 'Trang {current} trên {total}',
    zh: '第 {current} 页，共 {total} 页',
  },
  partner: { en: 'Partner', id: 'Mitra', vi: 'Đối tác', zh: '合作伙伴' },
  value: { en: 'Value', id: 'Nilai', vi: 'Giá trị', zh: '价值' },
  editRow: { en: 'Edit', id: 'Ubah', vi: 'Sửa', zh: '编辑' },
  duplicate: { en: 'Duplicate', id: 'Duplikasi', vi: 'Nhân bản', zh: '复制' },
  delete: { en: 'Delete', id: 'Hapus', vi: 'Xóa', zh: '删除' },
  drawerPartner: {
    en: 'Partner / Entity',
    id: 'Mitra / Entitas',
    vi: 'Đối tác / Thực thể',
    zh: '合作伙伴 / 实体',
  },
  drawerInvoice: {
    en: 'Invoice Number',
    id: 'Nomor Invoice',
    vi: 'Số hóa đơn',
    zh: '发票编号',
  },
  drawerAju: {
    en: 'AJU Number',
    id: 'Nomor Aju',
    vi: 'Số Aju',
    zh: 'AJU 编号',
  },
  drawerItemCount: {
    en: 'Item Quantity',
    id: 'Jumlah Barang',
    vi: 'Số lượng hàng',
    zh: '货物数量',
  },
  drawerValue: {
    en: 'Document Value',
    id: 'Nilai Dokumen',
    vi: 'Giá trị chứng từ',
    zh: '文件价值',
  },
  drawerSchemaCompletion: {
    en: 'Schema Completeness',
    id: 'Kelengkapan Schema',
    vi: 'Độ đầy đủ schema',
    zh: '字段完整度',
  },
  drawerCompletionHint: {
    en: '{percent}% of required fields completed',
    id: '{percent}% field wajib telah dilengkapi',
    vi: '{percent}% trường bắt buộc đã hoàn tất',
    zh: '已完成 {percent}% 必填字段',
  },
  drawerUpdated: {
    en: 'Last updated {date}',
    id: 'Terakhir diperbarui {date}',
    vi: 'Cập nhật cuối {date}',
    zh: '最后更新 {date}',
  },
  editNotice: {
    en: 'Edit Notice',
    id: 'Ubah Notice',
    vi: 'Sửa thông báo',
    zh: '编辑通知',
  },
  confirmDeleteTitle: {
    en: 'Delete Notice?',
    id: 'Hapus Notice?',
    vi: 'Xóa thông báo?',
    zh: '删除通知？',
  },
  confirmDeleteSubtitle: {
    en: 'Confirm deletion of document {formNo}',
    id: 'Konfirmasi penghapusan dokumen {formNo}',
    vi: 'Xác nhận xóa chứng từ {formNo}',
    zh: '确认删除文件 {formNo}',
  },
  confirmDeleteBody: {
    en: 'You are about to delete notice <b>{formNo}</b> for partner <b>{partner}</b>. This action cannot be undone.',
    id: 'Anda akan menghapus notice <b>{formNo}</b> untuk mitra <b>{partner}</b>. Tindakan ini tidak dapat dibatalkan.',
    vi: 'Bạn sắp xóa thông báo <b>{formNo}</b> của đối tác <b>{partner}</b>. Hành động này không thể hoàn tác.',
    zh: '您即将删除合作伙伴 <b>{partner}</b> 的通知 <b>{formNo}</b>。此操作无法撤销。',
  },
  confirmDeleteAju: {
    en: 'AJU Number',
    id: 'Nomor Aju',
    vi: 'Số Aju',
    zh: 'AJU 编号',
  },
  confirmDeleteStatus: {
    en: 'Status',
    id: 'Status',
    vi: 'Trạng thái',
    zh: '状态',
  },
  confirmDeleteValue: { en: 'Value', id: 'Nilai', vi: 'Giá trị', zh: '价值' },
  backupNote: {
    en: 'Make sure the data has been backed up',
    id: 'Pastikan data sudah di-backup',
    vi: 'Đảm bảo dữ liệu đã được sao lưu',
    zh: '请确保数据已备份',
  },
  deleteNotice: {
    en: 'Delete Notice',
    id: 'Hapus Notice',
    vi: 'Xóa thông báo',
    zh: '删除通知',
  },
  noticeSaved: {
    en: 'Notice saved successfully',
    id: 'Notice berhasil disimpan',
    vi: 'Đã lưu thông báo',
    zh: '通知已保存',
  },
  noticeDeleted: {
    en: 'Notice deleted successfully',
    id: 'Notice berhasil dihapus',
    vi: 'Đã xóa thông báo',
    zh: '通知已删除',
  },
  noticeDuplicated: {
    en: 'Notice duplicated as draft',
    id: 'Notice diduplikasi sebagai draft',
    vi: 'Đã sao chép thông báo thành bản nháp',
    zh: '通知已复制为草稿',
  },
  partnerNotSelected: {
    en: 'Partner not selected',
    id: 'Mitra belum dipilih',
    vi: 'Chưa chọn đối tác',
    zh: '尚未选择合作伙伴',
  },
}

const baseNoticeForm = {
  editTitle: {
    en: 'Edit Notice',
    id: 'Ubah Notice',
    vi: 'Sửa thông báo',
    zh: '编辑通知',
  },
  createTitle: {
    en: 'Create New Notice',
    id: 'Buat Notice Baru',
    vi: 'Tạo thông báo mới',
    zh: '新建通知',
  },
  headerTab: { en: 'Header', id: 'Header', vi: 'Tiêu đề', zh: '表头' },
  noticeKindLabel: {
    en: 'NOTICE TYPE',
    id: 'JENIS NOTICE',
    vi: 'LOẠI THÔNG BÁO',
    zh: '通知类型',
  },
  editing: { en: 'Editing', id: 'Mengedit', vi: 'Đang sửa', zh: '编辑中' },
  bcTypeLabel: {
    en: 'BC Document Type',
    id: 'Tipe Dokumen BC',
    vi: 'Loại chứng từ BC',
    zh: 'BC 单证类型',
  },
  cannotChange: {
    en: 'Cannot be changed',
    id: 'Tidak dapat diubah',
    vi: 'Không thể thay đổi',
    zh: '无法修改',
  },
  schemaReady: {
    en: 'Schema ready',
    id: 'Schema siap',
    vi: 'Schema đã sẵn sàng',
    zh: 'Schema 就绪',
  },
  headerCount: {
    en: '{count} header · {collections} collections',
    id: '{count} header · {collections} koleksi',
    vi: '{count} đầu mục · {collections} bộ sưu tập',
    zh: '{count} 表头 · {collections} 集合',
  },
  completePercent: {
    en: '{percent}% complete',
    id: '{percent}% lengkap',
    vi: '{percent}% hoàn tất',
    zh: '已完成 {percent}%',
  },
  mainData: {
    en: 'MAIN DATA',
    id: 'DATA UTAMA',
    vi: 'DỮ LIỆU CHÍNH',
    zh: '主要数据',
  },
  headerInfoBc: {
    en: 'Information for {label}',
    id: 'Informasi {label}',
    vi: 'Thông tin {label}',
    zh: '{label} 信息',
  },
  requiredFieldHint: {
    en: 'Fields marked with an asterisk are required per the document schema.',
    id: 'Field bertanda bintang wajib diisi sesuai schema dokumen.',
    vi: 'Các trường có dấu sao là bắt buộc theo schema.',
    zh: '带星号的字段为必填项，依据单证 schema。',
  },
  chooseLabel: {
    en: 'Choose {label}',
    id: 'Pilih {label}',
    vi: 'Chọn {label}',
    zh: '选择 {label}',
  },
  selectLabel: {
    en: 'Select {label}',
    id: 'Pilih {label}',
    vi: 'Chọn {label}',
    zh: '选择 {label}',
  },
  signatureBlock: {
    en: 'SIGNATURE',
    id: 'PERNYATAAN',
    vi: 'CHỮ KÝ',
    zh: '签字',
  },
  signResponsible: {
    en: 'Document Signatory',
    id: 'Penanggung Jawab Dokumen',
    vi: 'Người ký chứng từ',
    zh: '文件签署人',
  },
  signerName: {
    en: 'Signer Name *',
    id: 'Nama Penandatangan *',
    vi: 'Tên người ký *',
    zh: '签署人姓名 *',
  },
  signerNamePlaceholder: {
    en: 'Full name',
    id: 'Nama lengkap',
    vi: 'Họ và tên',
    zh: '姓名',
  },
  signerPosition: {
    en: 'Position *',
    id: 'Jabatan *',
    vi: 'Chức vụ *',
    zh: '职务 *',
  },
  signerPositionPlaceholder: {
    en: 'Position',
    id: 'Jabatan',
    vi: 'Chức vụ',
    zh: '职务',
  },
  signerDate: {
    en: 'Signature Date *',
    id: 'Tanggal Tanda Tangan *',
    vi: 'Ngày ký *',
    zh: '签字日期 *',
  },
  totalQty: {
    en: 'Total Item Qty',
    id: 'Total Qty Barang',
    vi: 'Tổng SL hàng',
    zh: '货物总数量',
  },
  totalNetto: {
    en: 'Total Net Weight',
    id: 'Total Netto',
    vi: 'Tổng trọng lượng tịnh',
    zh: '总净重',
  },
  totalCif: {
    en: 'Total CIF Value',
    id: 'Total Nilai CIF',
    vi: 'Tổng giá trị CIF',
    zh: 'CIF 总值',
  },
  documentValue: {
    en: 'Document Value',
    id: 'Nilai Dokumen',
    vi: 'Giá trị chứng từ',
    zh: '文件价值',
  },
  unitKg: { en: 'kg', id: 'kg', vi: 'kg', zh: 'kg' },
  barangTitle: { en: 'Goods', id: 'Barang', vi: 'Hàng hóa', zh: '货物' },
  barangHint: {
    en: 'Add goods details according to the {label} schema.',
    id: 'Tambahkan detail barang sesuai schema {label}.',
    vi: 'Thêm chi tiết hàng hóa theo schema {label}.',
    zh: '按 {label} schema 添加货物明细。',
  },
  addBarang: {
    en: 'Add Goods',
    id: 'Tambah Barang',
    vi: 'Thêm hàng hóa',
    zh: '添加货物',
  },
  itemCount: {
    en: 'Item Count',
    id: 'Jumlah Item',
    vi: 'Số mục',
    zh: '项目数',
  },
  totalQtyShort: {
    en: 'Total Qty',
    id: 'Total Qty',
    vi: 'Tổng SL',
    zh: '总数量',
  },
  totalCifShort: {
    en: 'Total CIF',
    id: 'Total CIF',
    vi: 'Tổng CIF',
    zh: 'CIF 合计',
  },
  noBarang: {
    en: 'No goods data yet',
    id: 'Belum ada data barang',
    vi: 'Chưa có dữ liệu hàng hóa',
    zh: '尚无货物数据',
  },
  noBarangHint: {
    en: 'Click add to create the first row.',
    id: 'Klik tombol tambah untuk membuat baris pertama.',
    vi: 'Nhấp nút thêm để tạo dòng đầu tiên.',
    zh: '点击添加按钮创建第一行。',
  },
  addData: {
    en: 'Add Data',
    id: 'Tambah data',
    vi: 'Thêm dữ liệu',
    zh: '添加数据',
  },
  belumLengkap: {
    en: 'Not yet complete',
    id: 'Belum lengkap',
    vi: 'Chưa hoàn tất',
    zh: '尚未完成',
  },
  uraianEmpty: {
    en: 'Description not filled',
    id: 'Uraian belum diisi',
    vi: 'Chưa điền mô tả',
    zh: '说明未填写',
  },
  unitDefault: { en: 'unit', id: 'unit', vi: 'đơn vị', zh: '件' },
  subCollection: {
    en: 'SUB-COLLECTION',
    id: 'SUB-KOLEKSI',
    vi: 'BỘ SƯU TẬP CON',
    zh: '子集合',
  },
  noTarif: {
    en: 'No tariff yet',
    id: 'Belum ada tarif',
    vi: 'Chưa có biểu thuế',
    zh: '暂无税率',
  },
  noTarifHint: {
    en: 'Import duty, PPh, PPN, or PPnBM per item.',
    id: 'Tarif Bea Masuk, PPh, PPN, atau PPnBM per barang.',
    vi: 'Thuế NK, PPh, PPN hoặc PPnBM cho mỗi mục.',
    zh: '每项的进口关税、PPh、PPN 或 PPnBM。',
  },
  noBahanBaku: {
    en: 'No raw materials yet',
    id: 'Belum ada bahan baku',
    vi: 'Chưa có nguyên liệu',
    zh: '暂无原材料',
  },
  noBahanBakuHint: {
    en: 'Required for BC 25, 261, 262, 27, 40, 41.',
    id: 'Wajib untuk BC 25, 261, 262, 27, 40, 41.',
    vi: 'Bắt buộc cho BC 25, 261, 262, 27, 40, 41.',
    zh: 'BC 25、261、262、27、40、41 必填。',
  },
  addTarif: {
    en: 'Add Tariff',
    id: 'Tambah Tarif',
    vi: 'Thêm biểu thuế',
    zh: '添加税率',
  },
  addBahanBaku: {
    en: 'Add Raw Material',
    id: 'Tambah Bahan Baku',
    vi: 'Thêm nguyên liệu',
    zh: '添加原材料',
  },
  fieldCol: { en: 'Field', id: 'Field', vi: 'Trường', zh: '字段' },
  valueCol: { en: 'Value', id: 'Nilai', vi: 'Giá trị', zh: '值' },
  noCol: { en: 'No', id: 'No', vi: 'STT', zh: '序号' },
  totalPungutan: {
    en: 'Total Duties',
    id: 'Total Pungutan',
    vi: 'Tổng thuế',
    zh: '税费合计',
  },
  totalJaminan: {
    en: 'Total Guarantee',
    id: 'Total Jaminan',
    vi: 'Tổng bảo lãnh',
    zh: '担保合计',
  },
  belumAda: {
    en: 'No data yet for {label}',
    id: 'Belum ada data {label}',
    vi: 'Chưa có dữ liệu {label}',
    zh: '暂无 {label} 数据',
  },
  autosaveNote: {
    en: 'Changes are saved as a local draft',
    id: 'Perubahan disimpan sebagai draft lokal',
    vi: 'Thay đổi được lưu thành bản nháp cục bộ',
    zh: '修改已保存为本地草稿',
  },
  saving: {
    en: 'Saving...',
    id: 'Menyimpan...',
    vi: 'Đang lưu...',
    zh: '保存中...',
  },
  saveDraft: {
    en: 'Save Draft',
    id: 'Simpan Draft',
    vi: 'Lưu bản nháp',
    zh: '保存草稿',
  },
  validateSubmit: {
    en: 'Validate & Submit',
    id: 'Validasi & Kirim',
    vi: 'Xác thực & Gửi',
    zh: '校验并提交',
  },
  validationError: {
    en: 'Document cannot be submitted:',
    id: 'Dokumen belum dapat dikirim:',
    vi: 'Chứng từ chưa thể gửi:',
    zh: '文件无法提交：',
  },
  serverError: {
    en: 'Unable to reach backend',
    id: 'Tidak dapat terhubung ke backend',
    vi: 'Không thể kết nối backend',
    zh: '无法连接后端',
  },
  required: { en: 'Required', id: 'Wajib diisi', vi: 'Bắt buộc', zh: '必填' },
  ajuFormat: {
    en: 'Must be exactly 26 alphanumeric characters',
    id: 'Harus tepat 26 huruf/angka',
    vi: 'Phải đúng 26 ký tự chữ/số',
    zh: '必须恰好 26 个字母/数字',
  },
  minOneBarang: {
    en: 'At least one goods item must be added',
    id: 'Minimal satu barang harus ditambahkan',
    vi: 'Phải thêm ít nhất một mục hàng hóa',
    zh: '至少需要添加一个货物明细',
  },
  minOneEntitas: {
    en: 'At least one entity must be added',
    id: 'Minimal satu entitas harus ditambahkan',
    vi: 'Phải thêm ít nhất một thực thể',
    zh: '至少需要添加一个实体',
  },
  minOneCollection: {
    en: 'At least one {collection} row must be added',
    id: 'Minimal satu data {collection} harus ditambahkan',
    vi: 'Phải thêm ít nhất một dòng {collection}',
    zh: '至少需要添加一条{collection}数据',
  },
  rowRequired: {
    en: 'Row {row}: {fields} are required',
    id: 'Baris {row}: {fields} wajib diisi',
    vi: 'Dòng {row}: {fields} bắt buộc',
    zh: '第 {row} 行：{fields} 必填',
  },
  barangTarifRequired: {
    en: 'Item {row}: tariff required',
    id: 'Barang {row}: barangTarif wajib ditambahkan',
    vi: 'Hàng {row}: phải có biểu thuế',
    zh: '货物 {row}：必须添加税率',
  },
  bahanBakuRequired: {
    en: 'Item {row}: raw material required',
    id: 'Barang {row}: bahanBaku wajib ditambahkan',
    vi: 'Hàng {row}: phải có nguyên liệu',
    zh: '货物 {row}：必须添加原材料',
  },
  addTarifLabel: {
    en: 'Add {label}',
    id: 'Tambah {label}',
    vi: 'Thêm {label}',
    zh: '添加 {label}',
  },
  tarifLabel: {
    en: 'Tariff and Facility',
    id: 'Tarif dan Fasilitas',
    vi: 'Bieu thue va Uu dai',
    zh: '税率与优惠',
  },
  barangDocLabel: {
    en: 'Goods Documents',
    id: 'Dokumen Barang',
    vi: 'Chung tu hang hoa',
    zh: '货物文件',
  },
  bahanBakuLabel: {
    en: 'Raw Materials',
    id: 'Bahan Baku',
    vi: 'Nguyen lieu',
    zh: '原材料',
  },
  spekKhususLabel: {
    en: 'Special Specification',
    id: 'Spesifikasi Khusus',
    vi: 'Quy cach dac biet',
    zh: '特殊规格',
  },
  pemilikLabel: {
    en: 'Goods Owner',
    id: 'Pemilik Barang',
    vi: 'Chu so huu hang hoa',
    zh: '货物所有人',
  },
  outbound: { en: 'OUTBOUND', id: 'KELUAR', vi: 'XUAT', zh: '出口' },
  inbound: { en: 'INBOUND', id: 'MASUK', vi: 'NHAP', zh: '进口' },
  descTail: {
    en: 'according to the schema',
    id: 'sesuai schema',
    vi: 'theo schema',
    zh: '根据 schema',
  },
}

const baseStatus = pickTranslations(statusTranslations)
const baseBcTypeName = pickTranslations(bcTypeNameTranslations)
const basePurpose = pickTranslations(purposeTranslations)
const baseYesNo = pickTranslations(yesNoTranslations)

function splitByLocale(map) {
  const out = { en: {}, id: {}, vi: {}, zh: {} }
  for (const [key, value] of Object.entries(map)) {
    out.en[key] = value.en
    out.id[key] = value.id
    out.vi[key] = value.vi
    out.zh[key] = value.zh
  }
  return out
}

const commonsByLocale = splitByLocale(baseCommon)
const appsByLocale = splitByLocale(baseApp)
const authByLocale = splitByLocale(baseAuth)
const profileByLocale = splitByLocale(baseProfile)
const shippingsByLocale = splitByLocale(baseShipping)
const arrivalsByLocale = splitByLocale(baseArrival)
const formsByLocale = splitByLocale(baseForm)
const workspacesByLocale = splitByLocale(baseWorkspace)
const noticeFormsByLocale = splitByLocale(baseNoticeForm)

function buildMessages() {
  const out = {}
  for (const loc of ['en', 'id', 'vi', 'zh']) {
    out[loc] = {
      common: commonsByLocale[loc],
      app: appsByLocale[loc],
      auth: authByLocale[loc],
      profile: profileByLocale[loc],
      shipping: shippingsByLocale[loc],
      arrival: arrivalsByLocale[loc],
      form: formsByLocale[loc],
      workspace: workspacesByLocale[loc],
      noticeForm: noticeFormsByLocale[loc],
      status: baseStatus,
      bcTypeName: baseBcTypeName,
      purpose: basePurpose,
      yesNo: baseYesNo,
    }
  }
  return out
}

const messages = buildMessages()

function resolveStoredLocale() {
  const allowed = ['en', 'id', 'vi', 'zh']
  if (typeof window === 'undefined' || !window.localStorage) return 'id'
  const stored = window.localStorage.getItem('bc-notice-locale')
  return allowed.includes(stored) ? stored : 'id'
}

export const i18n = createI18n({
  legacy: false,
  globalInjection: true,
  locale: resolveStoredLocale(),
  fallbackLocale: 'en',
  messages,
})

export {
  statusTranslations,
  bcTypeNameTranslations,
  purposeTranslations,
  yesNoTranslations,
}
