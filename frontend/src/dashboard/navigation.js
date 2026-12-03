/*
 * PC 사이드바와 모바일 전체 메뉴에 표시할 경로·메뉴명·아이콘을 정의한다.
 */
export const groups=[
  {label:'워크스페이스',items:[['/dashboard','운영 대시보드','LayoutDashboard']]},
  {label:'기준정보 및 농가 운영',items:[['/products','상품 관리','Package'],['/farms','농가 관리','House'],['/farm-feed-profiles','농가별 사료 보유량','Wheat'],['/farm-consumptions','농가별 일일 소비량','ChartNoAxesCombined'],['/suppliers','공급업체 관리','Factory'],['/supplier-products','공급업체별 상품','PackageCheck']]},
  {label:'AI 분석',items:[['/ai-forecast','AI 소비량 예측','ChartNoAxesCombined']]},
];

export const mobile=[['/dashboard','홈','House'],['/farms','농가','House'],['/suppliers','공급업체','Factory']];
