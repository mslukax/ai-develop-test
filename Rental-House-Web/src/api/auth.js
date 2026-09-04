import request from './request'

export function login(data) { return request.post('/auth/login', data) }
export function getUserInfo() { return request.get('/auth/info') }
export function logout() { return request.post('/auth/logout') }
export function changePassword(data) { return request.put('/auth/password', data) }
export function getMenuTree() { return request.get('/system/menu/tree') }
export function getCurrentMenus() { return request.get('/system/menu/current') }
export function getDictData(type) { return request.get('/system/dict/data/' + type) }
