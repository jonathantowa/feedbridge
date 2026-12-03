import {api, apiForm} from './commonApi.js';
/*
 * 인증 관련 백엔드 API 호출을 담당하는 모듈이다.
 * 전달 파라미터:
 * - login(loginId, password): 로그인 화면이 입력한 아이디와 비밀번호
 * 수신 위치:
 * - /auth/me 응답: toUser()에서 화면용 사용자 객체로 변환한다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - toUser(): /api/auth/me 응답 변환
 * - getSession(): 현재 세션 사용자 조회
 * - login(): /api/login 요청 후 세션 재조회
 */

function toUser(account) {
  if (!account) return null;
  const displayName = account.loginId || (account.role === 'MASTER' ? 'FeedBridge 관리자' : '사용자');
  return {
    id: account.accountId,
    accountId: account.accountId,
    loginId: account.loginId,
    name: displayName,
    role: account.role,
    type: account.role,
    isActive: account.isActive,
    businessId: account.businessId,
    businessName: account.business?.businessName || (account.role === 'MASTER' ? 'FeedBridge 관리자' : '')
  };
}

export async function getSession() {
  // GET /api/auth/me로 현재 세션의 사용자 정보를 조회한다.
  return {user: toUser(await api('/auth/me'))};
}

export async function login(loginId, password) {
  // Spring Security의 /api/login에 form 형식으로 로그인 정보를 전송한다.
  await apiForm('/login', {login_id: loginId, password});
  return getSession();
}

// POST /api/logout으로 세션을 종료한다.
export const logout = () => api('/logout', undefined, {method: 'POST'});
