import request from './request'

// 用户管理
export const userPage = p => request.get('/system/user/page', { params: p })
export const userGet = id => request.get('/system/user/' + id)
export const userSave = d => request.post('/system/user', d)
export const userUpdate = d => request.put('/system/user', d)
export const userDelete = id => request.delete('/system/user/' + id)
export const userResetPwd = id => request.put('/system/user/reset/' + id)

// 角色管理
export const roleList = () => request.get('/system/role/list')
export const rolePage = p => request.get('/system/role/page', { params: p })
export const roleGet = id => request.get('/system/role/' + id)
export const roleSave = d => request.post('/system/role', d)
export const roleUpdate = d => request.put('/system/role', d)
export const roleDelete = id => request.delete('/system/role/' + id)
export const roleMenuIds = id => request.get('/system/role/menus/' + id)
export const roleAssignMenus = (id, ids) => request.put('/system/role/menus/' + id, ids)

// 菜单管理
export const menuTree = () => request.get('/system/menu/tree')
export const menuSave = d => request.post('/system/menu', d)
export const menuUpdate = d => request.put('/system/menu', d)
export const menuDelete = id => request.delete('/system/menu/' + id)

// 字典管理
export const dictTypePage = p => request.get('/system/dict/type/page', { params: p })
export const dictTypeSave = d => request.post('/system/dict/type', d)
export const dictTypeUpdate = d => request.put('/system/dict/type', d)
export const dictTypeDelete = id => request.delete('/system/dict/type/' + id)
export const dictDataPage = p => request.get('/system/dict/data/page', { params: p })
export const dictDataSave = d => request.post('/system/dict/data', d)
export const dictDataUpdate = d => request.put('/system/dict/data', d)
export const dictDataDelete = id => request.delete('/system/dict/data/' + id)

// 系统配置
export const configPage = p => request.get('/system/config/page', { params: p })
export const configGet = id => request.get('/system/config/' + id)
export const configSave = d => request.post('/system/config', d)
export const configUpdate = d => request.put('/system/config', d)
export const configDelete = id => request.delete('/system/config/' + id)

// 日志
export const loginLogPage = p => request.get('/system/log/login', { params: p })
export const operLogPage = p => request.get('/system/log/oper', { params: p })

// 通知公告
export const noticePage = p => request.get('/system/notice/page', { params: p })
export const noticeGet = id => request.get('/system/notice/' + id)
export const noticeSave = d => request.post('/system/notice', d)
export const noticeUpdate = d => request.put('/system/notice', d)
export const noticeDelete = id => request.delete('/system/notice/' + id)

// 文件上传
export const uploadFile = file => {
  const fd = new FormData()
  fd.append('file', file)
  return request.post('/upload', fd)
}
