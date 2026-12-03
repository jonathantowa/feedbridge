import {api} from './commonApi.js';
/* 사업자 CRUD API 연결 모음이다. id는 URL 경로로, data는 JSON 요청 본문으로 전달한다. */

export const getBusinesses = () => api('/businesses');
export const getBusiness = id => api(`/businesses/${id}`);
export const createBusiness = data => api('/businesses', data, {method: 'POST'});
export const updateBusiness = (id, data) => api(`/businesses/${id}`, data, {method: 'PUT'});
export const deactivateBusiness = id => api(`/businesses/${id}/deactivate`, undefined, {method: 'PATCH'});
export const deleteBusiness = id => api(`/businesses/${id}`, undefined, {method: 'DELETE'});
