import {lazy,Suspense} from 'react';
import AiForecastPage from './dashboard/AiForecastPage.jsx';
import {Routes,Route,Navigate,useLocation} from 'react-router';
import {configureStatusTone} from './common/components/StatusBadge.jsx';
import {statusTone} from './dashboard/statusPresentation.js';
import {configureAccountHook} from './common/hooks/useAccount.js';
import {useSession} from './auth/session.jsx';
import {navigation} from './common/utils/navigationRegistry.js';
import {groups,mobile} from './dashboard/navigation.js';
import AdminLayout from './common/layouts/AdminLayout.jsx';
import EmptyState from './common/components/EmptyState.jsx';
import {Entry,Gate} from './auth/access.jsx';
import LoginPage from './auth/LoginPage.jsx';
import MasterLayout from './master/MasterLayout.jsx';
import MasterOverview from './master/MasterOverview.jsx';
import BusinessListPage from './master/BusinessListPage.jsx';
import BusinessDetailPage from './master/BusinessDetailPage.jsx';
import BusinessFormPage from './master/BusinessFormPage.jsx';
import AccountListPage from './master/AccountListPage.jsx';
import AccountDetailPage from './master/AccountDetailPage.jsx';
import DirectoryDeletePage from './master/components/DirectoryDeletePage.jsx';
import AccountFormPage from './master/AccountFormPage.jsx';
import ProfilePage from './auth/ProfilePage.jsx';
import SupplierProductListPage from './supplier-products/SupplierProductListPage.jsx';
/*
 * 애플리케이션의 React 라우팅 진입점이다.
 * Gate는 session.jsx의 user.type으로 마스터·사업자 경로를 분리하고, :id 경로 값은 각 상세 화면이 useParams로 받는다.
 * 주석 적용 위치: routes 28행, MASTER Route 35행, BUSINESS Route 35행 기준
 */
configureAccountHook(useSession);navigation.groups.splice(0,navigation.groups.length,...groups);Object.assign(navigation,{mobile});configureStatusTone(statusTone);
const DashboardPage=lazy(()=>import('./dashboard/DashboardPage.jsx'));const ProductListPage=lazy(()=>import('./products/ProductListPage.jsx'));const ProductFormPage=lazy(()=>import('./products/ProductFormPage.jsx'));const ProductDetailPage=lazy(()=>import('./products/ProductDetailPage.jsx'));const FarmListPage=lazy(()=>import('./farms/FarmListPage.jsx'));const FarmFormPage=lazy(()=>import('./farms/FarmFormPage.jsx'));const FarmDetailPage=lazy(()=>import('./farms/FarmDetailPage.jsx'));const FarmFeedProfileListPage=lazy(()=>import('./farms/FarmFeedProfileListPage.jsx'));const FarmFeedProfileFormPage=lazy(()=>import('./farms/FarmFeedProfileFormPage.jsx'));const FarmFeedProfileDetailPage=lazy(()=>import('./farms/FarmFeedProfileDetailPage.jsx'));const FarmDailyConsumptionListPage=lazy(()=>import('./farms/FarmDailyConsumptionListPage.jsx'));const FarmDailyConsumptionFormPage=lazy(()=>import('./farms/FarmDailyConsumptionFormPage.jsx'));const FarmDailyConsumptionDetailPage=lazy(()=>import('./farms/FarmDailyConsumptionDetailPage.jsx'));const SupplierListPage=lazy(()=>import('./suppliers/SupplierListPage.jsx'));const SupplierFormPage=lazy(()=>import('./suppliers/SupplierFormPage.jsx'));const SupplierDetailPage=lazy(()=>import('./suppliers/SupplierDetailPage.jsx'));
const FarmFeedProfileOverviewPage=lazy(()=>import('./farms/FarmFeedProfileOverviewPage.jsx'));
const FarmDailyConsumptionOverviewPage=lazy(()=>import('./farms/FarmDailyConsumptionOverviewPage.jsx'));
// 사업자 인증 후 AdminLayout 안에서 렌더링할 업무 화면 경로와 페이지 컴포넌트를 선언한다.
const routes=[
 {path:'/ai-forecast',Page:AiForecastPage},
 {path:'/farm-feed-profiles',Page:FarmFeedProfileOverviewPage},{path:'/farm-consumptions',Page:FarmDailyConsumptionOverviewPage},
 {path:'/dashboard',Page:DashboardPage},{path:'/products',Page:ProductListPage},{path:'/products/new',Page:ProductFormPage},{path:'/products/:productId',Page:ProductDetailPage},{path:'/products/:productId/update',Page:ProductFormPage,props:{mode:'update'}},{path:'/products/:productId/delete',Page:ProductDetailPage,props:{view:'delete'}},
 {path:'/farms',Page:FarmListPage},{path:'/farms/new',Page:FarmFormPage},{path:'/farms/:farmId',Page:FarmDetailPage},{path:'/farms/:farmId/update',Page:FarmFormPage,props:{mode:'update'}},{path:'/farms/:farmId/delete',Page:FarmDetailPage,props:{view:'delete'}},{path:'/farms/:farmId/feed-profiles',Page:FarmFeedProfileListPage},{path:'/farms/:farmId/feed-profiles/new',Page:FarmFeedProfileFormPage},{path:'/farms/:farmId/feed-profiles/:profileId',Page:FarmFeedProfileDetailPage},{path:'/farms/:farmId/feed-profiles/:profileId/update',Page:FarmFeedProfileFormPage,props:{mode:'update'}},{path:'/farms/:farmId/consumptions',Page:FarmDailyConsumptionListPage},{path:'/farms/:farmId/consumptions/new',Page:FarmDailyConsumptionFormPage},{path:'/farms/:farmId/consumptions/:consumptionId',Page:FarmDailyConsumptionDetailPage},{path:'/farms/:farmId/consumptions/:consumptionId/update',Page:FarmDailyConsumptionFormPage,props:{mode:'update'}},
 {path:'/suppliers',Page:SupplierListPage},{path:'/suppliers/new',Page:SupplierFormPage},{path:'/suppliers/:supplierId',Page:SupplierDetailPage},{path:'/suppliers/:supplierId/update',Page:SupplierFormPage,props:{mode:'update'}},{path:'/suppliers/:supplierId/delete',Page:SupplierDetailPage,props:{view:'delete'}}
];
export default function App(){const location=useLocation();return <Suspense fallback={<div className="page-loading">FeedBridge 화면을 불러오는 중…</div>}><Routes><Route index element={<Entry/>}/><Route path="/login" element={<LoginPage/>}/><Route element={<Gate type="MASTER"/>}><Route path="/master" element={<MasterLayout/>}><Route index element={<Navigate replace to="/master/dashboard"/>}/><Route path="dashboard" element={<MasterOverview/>}/>{[{kind:'businesses',List:BusinessListPage,Detail:BusinessDetailPage,Form:BusinessFormPage},{kind:'accounts',List:AccountListPage,Detail:AccountDetailPage,Form:AccountFormPage}].map(({kind,List,Detail,Form})=><Route key={kind} path={kind}><Route index element={<List/>}/><Route path="new" element={<Form mode="new"/>}/><Route path=":id" element={<Detail/>}/><Route path=":id/update" element={<Form mode="update"/>}/><Route path=":id/status" element={<Form mode="status"/>}/><Route path=":id/delete" element={<DirectoryDeletePage kind={kind}/>}/></Route>)}<Route path="accounts/:id/reset-password" element={<AccountFormPage mode="reset-password"/>}/><Route path="profile" element={<ProfilePage/>}/></Route></Route><Route element={<Gate type="BUSINESS"/>}><Route element={<AdminLayout/>}><Route path="/profile" element={<ProfilePage/>}/>{routes.map(({path,Page,props})=><Route key={path} path={path} element={<Page key={location.pathname} {...props}/>}/>) }<Route path="/supplier-products" element={<SupplierProductListPage view="list"/>}/><Route path="/supplier-products/new" element={<SupplierProductListPage view="create"/>}/><Route path="/supplier-products/:supplierProductId" element={<SupplierProductListPage view="detail"/>}/><Route path="/supplier-products/:supplierProductId/update" element={<SupplierProductListPage view="update"/>}/><Route path="/supplier-products/:supplierProductId/delete" element={<SupplierProductListPage view="delete"/>}/><Route path="*" element={<EmptyState title="페이지를 찾을 수 없습니다" action="대시보드" to="/dashboard"/>}/></Route></Route></Routes></Suspense>}
