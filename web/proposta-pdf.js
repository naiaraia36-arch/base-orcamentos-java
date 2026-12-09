/* Gera uma proposta A4 a partir dos valores já calculados pelo Java. */
window.baixarProposta = function ({obra, cliente, empresa, data, itens, calculo, dias, horas, taxa}) {
  const d = new window.jspdf.jsPDF({unit:'mm',format:'a4',compress:true,putOnlyUsedFonts:true});
  for (const [peso, estilo] of [['Regular','normal'],['Bold','bold']]) {
    const nome='LiberationSans-'+peso+'.ttf';
    d.addFileToVFS(nome,window.fontesPdf[peso]);
    d.addFont(nome,'OrcaSans',estilo);
  }
  const verde='#16483f', escuro='#172a2a', suave='#50645d', linha='#d6dfd9', claro='#edf4ed', branco='#ffffff';
  const esquerda=17, direita=193, largura=direita-esquerda, limite=276;
  const moeda=n=>new Intl.NumberFormat('pt-PT',{style:'currency',currency:'EUR',useGrouping:'always'}).format(n).replace(/[\u00a0\u202f]/g,' ');
  const letra=(t,x,y,s=10,forte=false,cor=escuro,align='left')=>{
    d.setFont('OrcaSans',forte?'bold':'normal');d.setFontSize(s);d.setTextColor(cor);
    d.text(String(t),x,y,{align});
  };
  const textoEmLinhas=(t,w,s=10,forte=false)=>{
    d.setFont('OrcaSans',forte?'bold':'normal');d.setFontSize(s);
    return d.splitTextToSize(t,w);
  };
  const linhas=(t,x,y,s=10,forte=false,cor=escuro)=>t.forEach((v,i)=>letra(v,x,y+i*4.5,s,forte,cor));
  const traço=(x1,y,x2,cor=linha)=>{d.setDrawColor(cor);d.setLineWidth(.3);d.line(x1,y,x2,y);};
  const fundo=(x,y,w,h,cor)=>{d.setFillColor(cor);d.rect(x,y,w,h,'F');};
  function topo(seguimento){
    fundo(esquerda,15,largura,2,verde);
    letra('OrçaObra',esquerda,24,12,true,verde);
    letra(data,direita,24,9,false,suave,'right');
    letra(seguimento?'Orçamento de remodelação · continuação':'Orçamento de remodelação',esquerda,seguimento?36:39,seguimento?16:24,true);
    return seguimento?47:50;
  }
  let y=topo(false);
  const dados=[
    {titulo:'Obra',nome:obra,detalhes:[]},
    {titulo:'Cliente',nome:cliente,detalhes:[]},
    {titulo:'Empresa responsável',nome:empresa.nome,detalhes:[empresa.nif&&('NIF: '+empresa.nif),empresa.telefone&&('Tel.: '+empresa.telefone)].filter(Boolean)}
  ].filter(x=>x.nome||x.detalhes.length);
  if(dados.length){
    const passo=largura/dados.length;
    const campos=dados.map(({titulo,nome,detalhes},i)=>({
      titulo,x:esquerda+i*passo+4,
      ls:nome?textoEmLinhas(nome,passo-8,10,true):[],
      ds:detalhes.flatMap(v=>textoEmLinhas(v,passo-8,8))
    }));
    const altura=12+Math.max(...campos.map(c=>c.ls.length*4.5+c.ds.length*4.5));
    fundo(esquerda,y,largura,altura,claro);
    campos.forEach(c=>{
      letra(c.titulo,c.x,y+6,8,false,suave);
      linhas(c.ls,c.x,y+11,10,true);
      linhas(c.ds,c.x,y+11+c.ls.length*4.5,8,false,suave);
    });
    y+=altura+7;
  }
  function seção(titulo){
    letra(titulo,esquerda,y+1,13,true,verde);y+=6;
  }
  function colunas(){
    fundo(esquerda,y,largura,8,verde);
    letra('Material',esquerda+3,y+5.4,8,true,branco);
    letra('Loja',104,y+5.4,8,true,branco);
    letra('Qtd.',145,y+5.4,8,true,branco,'right');
    letra('Preço unit.',168,y+5.4,8,true,branco,'right');
    letra('Subtotal',direita-3,y+5.4,8,true,branco,'right');
    y+=8;
  }
  seção('Materiais');
  if(itens.length) colunas(); else {letra('Sem materiais neste orçamento.',esquerda,y+4,9,false,suave);y+=9;}
  itens.forEach((item,i)=>{
    const nome=textoEmLinhas(item.nome,80,9,true), loja=textoEmLinhas(item.loja||'—',33,8);
    const altura=Math.max(9,Math.max(nome.length,loja.length)*4.5+4.5);
    if(y+altura>limite){d.addPage();y=topo(true);seção('Materiais · continuação');colunas();}
    if(i%2===0) fundo(esquerda,y,largura,altura,'#f5f8f6');
    linhas(nome,esquerda+3,y+5.8,9,true);linhas(loja,104,y+5.8,8,false,suave);
    letra(item.qtd,145,y+5.8,9,false,escuro,'right');
    letra(moeda(Number(item.preco.replace(',','.'))),168,y+5.8,8,false,escuro,'right');
    letra(moeda(calculo.subtotais[i]),direita-3,y+5.8,8,true,escuro,'right');
    y+=altura;traço(esquerda,y,direita);
  });
  y+=11;
  if(y+58.5>limite){d.addPage();y=topo(true);}
  seção('Mão de obra');
  letra(dias+' dias × '+horas+' h/dia = '+calculo.horas+' h a '+moeda(taxa)+'/h',esquerda,y+4,10);
  letra(moeda(calculo.maoDeObra),direita,y+4,10,true,escuro,'right');
  y+=12;traço(esquerda,y,direita);
  const sx=106;
  letra('Subtotal de materiais',sx,y+7,9,false,suave);letra(moeda(calculo.materiais),direita,y+7,10,true,escuro,'right');
  letra('Subtotal de mão de obra',sx,y+13,9,false,suave);letra(moeda(calculo.maoDeObra),direita,y+13,10,true,escuro,'right');
  fundo(sx,y+17,direita-sx,13,verde);
  letra('TOTAL ESTIMADO',sx+4,y+25.5,9,true,branco);
  letra(moeda(calculo.total),direita-4,y+26,15,true,branco,'right');
  letra('IVA e transporte não discriminados neste orçamento.',esquerda,y+40,8,false,suave);
  const total=d.getNumberOfPages();
  for(let i=1;i<=total;i++){
    d.setPage(i);traço(esquerda,281,direita);
    letra('OrçaObra  |  Orçamento de remodelação',esquerda,286,8,false,suave);
    letra(i+' / '+total,direita,286,8,false,suave,'right');
  }
  const slug=(obra||'remodelacao').normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase().replace(/[^a-z0-9]+/g,'-').replace(/^-|-$/g,'').slice(0,55)||'remodelacao';
  d.setProperties({title:'Orçamento de remodelação',subject:obra||'Proposta de remodelação',creator:'OrçaObra'});
  d.save('Orcamento-'+slug+'.pdf');
};
