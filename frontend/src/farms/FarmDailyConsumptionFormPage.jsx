import FeedRecordForm from './FeedRecordForm.jsx';
import {createFarmDailyConsumption,getFarmDailyConsumption,updateFarmDailyConsumption} from '../api/farmDailyConsumptionApi.js';
import {validateFarmDailyConsumption} from '../rules/farmDailyConsumptionRules.js';
/* URL 식별자와 요청값 처리는 공통 입력 화면에서 담당한다. */
export default function FarmDailyConsumptionFormPage({mode='new'}){return <FeedRecordForm mode={mode} consumption={true} load={getFarmDailyConsumption} create={createFarmDailyConsumption} update={updateFarmDailyConsumption} validate={validateFarmDailyConsumption}/>}
