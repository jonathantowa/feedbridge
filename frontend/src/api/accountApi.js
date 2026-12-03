import {api} from './commonApi.js';
/* 계정 CRUD API 연결 모음이다. id는 URL 경로로, data는 JSON 요청 본문으로 전달한다. */

export const getAccounts = () => api('/accounts');
export const getAccount = id => api(`/accounts/${id}`);
export const createAccount = data => api('/accounts', data, {method: 'POST'});
export const updateAccount = (id, data) => api(`/accounts/${id}`, data, {method: 'PUT'});
export const deactivateAccount = id => api(`/accounts/${id}/deactivate`, undefined, {method: 'PATCH'});
export const deleteAccount = id => api(`/accounts/${id}`, undefined, {method: 'DELETE'});
