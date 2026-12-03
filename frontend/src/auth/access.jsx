import {Navigate,Outlet,useLocation} from 'react-router';
import {homeFor,useSession} from './session.jsx';
/*
 * 라우트 접근 제어 컴포넌트이다.
 * 입력: Route가 전달한 type과 Session Context의 user | 반환: 허용된 하위 Outlet 또는 Navigate 이동
 * 주석 적용 위치: Gate() 4행, Entry() 10행 기준
 */
export function Gate({type}){
  const {user}=useSession(),location=useLocation();
  // 로그인 전 요청 경로를 state.from에 보관해 로그인 성공 후 원래 경로로 돌아갈 수 있게 한다.
  if(!user)return <Navigate replace to="/login" state={{from:location.pathname+location.search}}/>;
  if(type!==user.type)return <Navigate replace to={homeFor(user)}/>;
  return <Outlet/>;
}
export function Entry(){const {user}=useSession();return <Navigate replace to={user?homeFor(user):'/login'}/>;}
