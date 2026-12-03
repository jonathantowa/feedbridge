import {useEffect, useState} from 'react';
import {Navigate, useLocation, useNavigate} from 'react-router';
import {ArrowRight, Eye, EyeOff, UserRound, KeyRound} from 'lucide-react';
import {homeFor, useSession} from './session.jsx';
import Brand from '../common/components/Brand.jsx';
/*
 * 로그인 화면이다.
 * 전달 파라미터:
 * - props: 없음
 * - location.state.from: 로그인 전 사용자가 접근하려던 보호 경로
 * 수신 위치:
 * - useSession(): user와 login() 함수를 받는다.
 * - useLocation(): from 경로를 받는다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - LoginPage 상태 선언과 Session 수신: 18행부터
 * - enter(): 로그인 API 요청과 성공·실패 처리: 31행부터
 * - form onSubmit: 입력값을 enter()에 전달하는 위치: 57행부터
 */

function readId() {
    try {
        return localStorage.getItem('fb-remember-id') || '';
    } catch {
        return '';
    }
}

export default function LoginPage() {
    // Session Context에서 현재 사용자와 로그인 함수를 받는다.
    const {user, login} = useSession(),
        navigate = useNavigate(),
        location = useLocation();
    const [loginId, setLoginId] = useState(readId),
        [password, setPassword] = useState(''),
        [remember, setRemember] = useState(() => !!readId());
    const [shown, setShown] = useState(false),
        [touched, setTouched] = useState({}),
        [busy, setBusy] = useState(false),
        [message, setMessage] = useState('');
    useEffect(() => {
        document.title = '로그인 · FeedBridge';
    }, []);
    if (user) return <Navigate to={homeFor(user)} replace/>;
    const idError = touched.id && !loginId.trim() ? '로그인 아이디를 입력해 주세요.' : '';
    const pwError = touched.password && !password ? '비밀번호를 입력해 주세요.' : '';

    async function enter(loginId, secret) {
        if (busy) return;
        setTouched({id: true, password: true});
        if (!loginId.trim() || !secret) {
            document.getElementById(!loginId.trim() ? 'login-id' : 'login-password')?.focus();
            return;
        }
        setMessage('');
        setBusy(true);
        try {
            // login()이 /api/login 요청과 /api/auth/me 사용자 조회를 수행한다.
            const account = await login(loginId.trim(), secret);
            try {
                if (remember) localStorage.setItem('fb-remember-id', loginId.trim()); else localStorage.removeItem('fb-remember-id');
            } catch {
            }
            // 로그인 전 보호 경로가 있으면 권한에 맞는 경로인지 확인한 뒤 이동한다.
            const requested = location.state?.from;
            const permitted = typeof requested === 'string' && requested.startsWith('/') && !requested.startsWith('//') && (account.type === 'MASTER' ? requested.startsWith('/master/') : !requested.startsWith('/master'));
            navigate(permitted ? requested : homeFor(account), {replace: true});
        } catch (e) {
            setMessage(e.status > 0 ? '아이디 또는 비밀번호가 정확하지 않습니다.' : e.message);
        } finally {
            setBusy(false);
        }
    }

    return <main className="entry-page">
        <section className="entry-form-area" aria-label="로그인">
            <div className="entry-form-wrap">
                <h1>로그인</h1>
                <form noValidate onSubmit={e => {
                    e.preventDefault();
                    enter(loginId, password);;
                }}>
                    <label htmlFor="login-id">아이디</label>
                    <div className={'entry-input ' + (idError ? 'invalid' : '')}>
                      <UserRound size={18}/>
                      <input id="login-id" value={loginId} autoComplete="username" placeholder="아이디 입력"
                             onChange={e=>
                             {
                                setLoginId(e.target.value);
                                setMessage('');
                             }
                                      }
                             onBlur={() => setTouched(t => ({...t, id: true}))} aria-invalid={!!idError}
                        aria-describedby={idError ? 'id-err' : undefined}/></div>
                    {idError && <p id="id-err" className="field-error">{idError}</p>}
                    <label htmlFor="login-password">비밀번호</label>
                    <div className={'entry-input ' + (pwError ? 'invalid' : '')}><KeyRound size={18}/><input
                        id="login-password" type={shown ? 'text' : 'password'} value={password}
                        autoComplete="current-password" placeholder="비밀번호 입력" onChange={e => {
                        setPassword(e.target.value);
                        setMessage('');
                    }} onBlur={() => setTouched(t => ({...t, password: true}))} aria-invalid={!!pwError}
                        aria-describedby={pwError ? 'pw-err' : undefined}/>
                        <button type="button" aria-label={shown ? '비밀번호 숨기기' : '비밀번호 보기'} aria-pressed={shown}
                                onClick={() => setShown(v => !v)}>{shown ? <EyeOff size={18}/> :
                            <Eye size={18}/>}</button>
                    </div>
                    {pwError && <p id="pw-err" className="field-error">{pwError}</p>}
                    <label className="remember"><input type="checkbox" checked={remember}
                                                       onChange={e => setRemember(e.target.checked)}/>아이디 저장</label>
                    {message && <div className="login-feedback" role="alert">{message}</div>}
                    <button className="entry-submit" disabled={busy}>{busy ? '접속 중…' : '로그인'}<ArrowRight size={19}/>
                    </button>
                </form>
                <div className="entry-card-brand"><Brand/></div>
            </div>
        </section>
    </main>;
}
