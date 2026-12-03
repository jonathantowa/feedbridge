import {createContext, useContext, useEffect, useState} from 'react';
import {getSession, login as requestLogin, logout as requestLogout} from '../api/authApi.js';
/*
 * 세션 Context의 입력·출력 흐름
 * - getSession() 응답의 user를 상태로 저장해 하위 화면에 전달한다.
 * - login(loginId, password)과 logout()은 인증 API 요청 결과로 현재 사용자를 갱신한다.
 * 주석 적용 위치: refresh() 7행, login()/logout() 17행, homeFor() 25행 기준
 */
const Session = createContext(null);
export function SessionProvider({children}) {
  const [user,setUser]=useState(null),[ready,setReady]=useState(false),[problem,setProblem]=useState('');
  // /api/auth/me 응답으로 새로고침·포커스 복귀 시 현재 로그인 상태를 동기화한다.
  async function refresh(){
    try{setUser((await getSession()).user);setProblem('');}
    catch(e){if(e.status===401){setUser(null);setProblem('');}else setProblem(e.message);}
    finally{setReady(true);}
  }
  useEffect(()=>{
    refresh();
    window.addEventListener('focus',refresh);window.addEventListener('feedbridge-session',refresh);
    return ()=>{window.removeEventListener('focus',refresh);window.removeEventListener('feedbridge-session',refresh);};
  },[]);
  // LoginPage가 전달한 loginId·password로 로그인한 뒤 반환 user를 Context에 저장한다.
  async function login(loginId,password){const result=await requestLogin(loginId,password);setUser(result.user);return result.user;}
  async function logout(){await requestLogout();setUser(null);}
  if(!ready || problem) return <main className="page-loading"><strong>FeedBridge</strong><p>{problem||'워크스페이스를 불러오는 중…'}</p>{problem&&<button className="btn btn-primary" onClick={refresh}>다시 연결</button>}</main>;
  return <Session.Provider value={{user,login,logout,refresh}}>
    {children}
  </Session.Provider>;
}
export const useSession=()=>useContext(Session);
// 응답 user.type에 따라 마스터 또는 사업자 워크스페이스의 첫 경로를 결정한다.
export const homeFor=user=>user?.type==='MASTER'?'/master/dashboard':'/dashboard';
