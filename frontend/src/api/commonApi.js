import axios from 'axios';
/*
 * 모든 React API 모듈이 공통으로 사용하는 Axios 설정 파일이다.
 * 전달 파라미터:
 * - api(path, body, options): API 경로, 요청 본문, HTTP 옵션
 * - apiForm(path, values): form 형식으로 전송할 값
 * 수신 위치:
 * - /api/csrf 응답: readCsrfToken()에서 헤더 이름과 토큰을 받는다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - Axios client 생성: /api 기본 경로와 세션 쿠키 설정
 * - request interceptor: 상태 변경 요청의 CSRF 토큰 추가
 * - response interceptor: 401·403·409 등의 오류 변환
 */

export class ApiError extends Error {
  constructor(message, {status = 0, code = 'NETWORK_ERROR', fields = {}, cause} = {}) {
    super(message, cause === undefined ? undefined : {cause});
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
    this.fields = fields;
  }
}

// 모든 API 요청은 /api를 기본 경로로 하고 세션 쿠키를 함께 전송한다.
const client = axios.create({baseURL: '/api', withCredentials: true});
let csrfToken = null;
let csrfHeaderName = 'X-CSRF-TOKEN';

async function readCsrfToken() {
  // 상태 변경 요청 전에 CSRF 토큰과 실제 헤더 이름을 조회한다.
  const response = await axios.get('/api/csrf', {withCredentials: true, cache: 'no-store'});
  csrfToken = response.data?.token;
  csrfHeaderName = response.data?.headerName || 'X-CSRF-TOKEN';
  if (!csrfToken) throw new ApiError('CSRF 토큰을 확인할 수 없습니다.', {code: 'INVALID_RESPONSE'});
}

client.interceptors.request.use(async config => {
  const method = (config.method || 'get').toUpperCase();
  if (!['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method) && !config.url?.endsWith('/csrf')) {
    await readCsrfToken();
    config.headers[csrfHeaderName] = csrfToken;
  }
  return config;
});

client.interceptors.response.use(response => response, error => {
  const status = error.response?.status || 0;
  const path = error.config?.url || '';
  if (status === 401 && !path.endsWith('/login') && !path.endsWith('/auth/me')) {
    window.dispatchEvent(new Event('feedbridge-session'));
  }
  const data = error.response?.data;
  if (path.endsWith('/login') && status > 0) {
    throw new ApiError('아이디 또는 비밀번호가 정확하지 않습니다.', {
      status, code: 'LOGIN_FAILED', cause: error
    });
  }
  throw new ApiError(
    data?.message || data?.detail || (status === 403 ? '접근 권한이 없습니다.' : status === 409 ? '연결된 기록이 있어 삭제할 수 없습니다.' : '요청을 처리하지 못했습니다.'),
    {status, code: data?.code || (status === 403 ? 'FORBIDDEN' : 'HTTP_ERROR'), fields: data?.fields || {}, cause: error}
  );
});

export async function api(path, body, options = {}) {
  // body가 없으면 GET, body가 있으면 POST를 기본 HTTP 메서드로 사용한다.
  const method = (options.method || (body === undefined ? 'GET' : 'POST')).toUpperCase();
  const response = await client.request({
    url: path,
    method,
    data: body,
    params: options.params,
    signal: options.signal,
    headers: options.headers
  });
  return response.status === 204 ? null : response.data;
}

export async function apiForm(path, values) {
  // Spring Security formLogin이 받는 application/x-www-form-urlencoded 요청을 전송한다.
  const response = await client.post(path, new URLSearchParams(values), {
    headers: {'Content-Type': 'application/x-www-form-urlencoded'}
  });
  return response.status === 204 ? null : response.data;
}
