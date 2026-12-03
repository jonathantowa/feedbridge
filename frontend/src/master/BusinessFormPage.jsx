import DirectoryForm from './components/DirectoryForm.jsx';
/*
 * 사업자 등록·수정 화면의 경로 분기 컴포넌트이다.
 * mode props를 DirectoryForm에 전달해 new 또는 update 화면을 구성한다.
 */
// App.jsx 경로가 전달한 mode를 공통 사업자 폼에 넘긴다.
export default function BusinessFormPage({mode='new'}){return <DirectoryForm kind="businesses" mode={mode}/>;}
