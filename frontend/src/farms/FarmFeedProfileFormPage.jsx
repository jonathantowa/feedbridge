import FeedRecordForm from './FeedRecordForm.jsx';
import {createFarmFeedProfile,getFarmFeedProfile,updateFarmFeedProfile} from '../api/farmFeedProfileApi.js';
import {validateFarmFeedProfile} from '../rules/farmFeedProfileRules.js';
/* URL 식별자와 요청값 처리는 공통 입력 화면에서 담당한다. */
export default function FarmFeedProfileFormPage({mode='new'}){return <FeedRecordForm mode={mode} consumption={false} load={getFarmFeedProfile} create={createFarmFeedProfile} update={updateFarmFeedProfile} validate={validateFarmFeedProfile}/>}
