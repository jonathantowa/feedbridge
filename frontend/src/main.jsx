import React from 'react';
import {createRoot} from 'react-dom/client';
import {BrowserRouter} from 'react-router';
import 'bootstrap/dist/css/bootstrap.min.css';
import './common/styles/app.css';
import App from './App.jsx';
import {SessionProvider} from './auth/session.jsx';
import './common/styles/workspace.css';
/*
 * 브라우저 DOM의 root에 Router·세션 Provider·App을 순서대로 연결하는 React 진입 파일이다.
 * SessionProvider가 /api/auth/me 결과를 준비한 뒤 App의 권한 라우팅이 실행된다.
 */

class ErrorBoundary extends React.Component {
  state={error:null};
  static getDerivedStateFromError(error){return {error};}
  render(){if(this.state.error)return <main className="fatal-error"><h1>화면을 불러오지 못했습니다</h1><p>새로고침 후 다시 확인해 주세요.</p><button className="btn btn-primary" onClick={()=>window.location.reload()}>새로고침</button><details><summary>오류 내용</summary><pre>{this.state.error.message}</pre></details></main>;return this.props.children;}
}
// index.html의 root 요소에 전역 오류 경계, URL 라우터, 세션 Context, 화면 App을 마운트한다.
createRoot(document.getElementById('root')).render(<React.StrictMode><ErrorBoundary><BrowserRouter><SessionProvider><App/></SessionProvider></BrowserRouter></ErrorBoundary></React.StrictMode>);
