import DirectoryForm from './components/DirectoryForm.jsx';
import AccountPasswordResetForm from './components/AccountPasswordResetForm.jsx';
/*
 * 계정 등록·수정·비밀번호 재설정 화면의 경로 분기 컴포넌트이다.
 * 전달 파라미터:
 * - mode: new, update, reset-password
 * 수신 위치:
 * - App.jsx 라우트가 mode props를 전달한다.
 * 주석 적용 위치(현재 코드의 주석 포함 기준):
 * - mode가 reset-password이면 AccountPasswordResetForm을 반환한다.
 * - 그 외에는 DirectoryForm에 accounts 종류와 mode를 전달한다.
 */
export default function AccountFormPage({mode='new'}){
  // 비밀번호 재설정 경로는 별도 전용 폼을 사용한다.
  if(mode==='reset-password')return <AccountPasswordResetForm/>;
  // 계정 등록·수정은 사업자·계정 공통 폼에 accounts 종류를 전달한다.
  return <DirectoryForm kind="accounts" mode={mode}/>;
}
