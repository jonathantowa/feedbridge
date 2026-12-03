import {useState} from 'react';
import {askAiChatbot} from '../../api/aiApi.js';
import Icon from './Icon.jsx';

const categories={
  '재고 현황':['전체 총 재고량은?','농가별 보유량은?','상품별 재고 현황은?'],
  '소비량':['최근 7일 소비량은?','최근 14일 소비량은?','최근 30일 소비량은?','상품별 소비량 순위는?'],
  '공급업체':['등록된 공급업체는?','상품별 공급업체는?','납품 소요일은?'],
  '예측·공급':['향후 7일 예상 소비량은?','예상 소진일이 빠른 농가는?','재고가 부족한 농가는?','우선 공급 대상과 권장 공급량은?'],
};
function renderInline(text){return String(text).split(/(\*\*[^*]+\*\*)/g).map((part,index)=>{if(part.startsWith('**')&&part.endsWith('**')){const value=part.slice(2,-2);const tone=/긴급|부족|위험/.test(value)?'urgent':/확인 필요|주의/.test(value)?'warning':'strong';return <strong key={index} className={`ai-text-${tone}`}>{value}</strong>;}return <span key={index}>{part.replace(/^\s*[*-]\s+/,'')}</span>;});}
function renderAgentText(text){
  const lines=String(text).split('\n');
  return <>{lines.map((line,index)=>{
    if(/^\s*\|/.test(line)){
      const cells=line.split('|').slice(1,-1).map(cell=>cell.trim());
      if(cells.every(cell=>/^[-: ]+$/.test(cell)))return null;
      return <div key={index} className="ai-response-table-row">{cells.map((cell,cellIndex)=><span key={cellIndex}>{renderInline(cell)}</span>)}</div>;
    }
    return <span key={index}>{renderInline(line)}{index<lines.length-1&&<br/>}</span>;
  })}</>;
}
export default function AiChatbotWidget(){
  const [open,setOpen]=useState(false),[category,setCategory]=useState(null),[question,setQuestion]=useState(''),[messages,setMessages]=useState([]),[pending,setPending]=useState(false);
  async function submitQuestion(text,intentCode=null){text=text.trim();if(!text||pending)return;if(!intentCode){for(const [name,items] of Object.entries(categories)){if(items.includes(text)){intentCode=`${name}:${text}`;break;}}}setMessages(current=>[...current,{role:'user',text},{role:'assistant',text:'AI 에이전트가 공급 결과를 확인하고 있습니다…',pending:true}]);setQuestion('');setPending(true);try{const response=await askAiChatbot(text,intentCode);setMessages(current=>[...current.slice(0,-1),{role:'assistant',text:response.answer}]);}catch(error){setMessages(current=>[...current.slice(0,-1),{role:'assistant',text:error.message||'AI 에이전트 응답을 불러오지 못했습니다.',error:true}]);}finally{setPending(false);}}
  function chooseCategory(name){setCategory(name);setMessages(current=>[...current,{role:'assistant',text:`${name} 질문을 선택하세요.`}]);}
  function submit(event){event.preventDefault();submitQuestion(question,null);setQuestion('');}
  return <><button type="button" className="ai-chat-toggle" aria-label="AI 에이전트 열기" title="AI 에이전트 열기" aria-expanded={open} aria-controls="ai-chat-panel" onClick={()=>setOpen(value=>!value)}><img className="ai-agent-soft-image" src="/ai-agent-soft.jpg" alt="AI AGENT" /></button>{open&&<section id="ai-chat-panel" className="ai-chat-panel" aria-label="AI 공급 운영 에이전트"><header><div><b>AI 공급 운영 에이전트</b><small>먼저 업무 범위를 선택하거나 직접 질문하세요.</small></div><button type="button" className="icon-button" aria-label="AI 에이전트 닫기" onClick={()=>setOpen(false)}><Icon name="X" size={18}/></button></header><div className="ai-chat-messages" aria-live="polite">{!messages.length&&<p className="ai-chat-welcome">안녕하세요. 어떤 업무를 도와드릴까요?</p>}{messages.map((message,index)=><p key={index} className={`ai-chat-bubble ${message.role}${message.error?' error':''}`}>{message.pending&&<Icon name="LoaderCircle" size={14} className="ai-chat-loading"/>}{message.role==='assistant'&&!message.pending?renderAgentText(message.text):message.text}</p>)}</div><div className="ai-chat-quick"><div className="ai-chat-tabs" role="tablist" aria-label="업무 질문 카테고리">{Object.keys(categories).map(name=><button key={name} type="button" className={category===name?'active':''} onClick={()=>chooseCategory(name)}>{name}</button>)}</div>{category&&<div className="ai-chat-suggestions">{categories[category].map(text=><button key={text} type="button" onClick={()=>submitQuestion(text)} disabled={pending}>{text}</button>)}</div>}</div><form onSubmit={submit}><label className="visually-hidden" htmlFor="ai-chat-question">AI 에이전트 직접 질문</label><input id="ai-chat-question" value={question} maxLength="500" onChange={event=>setQuestion(event.target.value)} placeholder="원하는 답변이 없으면 직접 질문하세요" disabled={pending}/><button className="btn btn-primary" type="submit" disabled={pending||!question.trim()}>전송</button></form></section>}</>;
}
