(function(){
  const api='http://localhost:8080';
  const key='votezy_auth';
  function session(){try{return JSON.parse(sessionStorage.getItem(key)||'null')}catch{return null}}
  function clear(){sessionStorage.removeItem(key);localStorage.removeItem('loggedIn')}
  function save(data){sessionStorage.setItem(key,JSON.stringify(data));if(data.role==='ADMIN')localStorage.setItem('loggedIn','true');else localStorage.removeItem('loggedIn')}
  function logout(){clear();location.href='login.html'}
  const original=window.fetch.bind(window);
  window.fetch=function(input,init={}){
    const raw=typeof input==='string'||input instanceof URL?String(input):input.url;
    const url=new URL(raw,location.href), user=session();
    const isApi=(url.origin===api||url.origin==='http://127.0.0.1:8080')&&url.pathname.startsWith('/api/');
    const isPublic=['/api/auth/login','/api/auth/register'].includes(url.pathname);
    if(!isApi||isPublic||!user?.token)return original(input,init);
    const headers=new Headers(init.headers||(input instanceof Request?input.headers:undefined));
    headers.set('Authorization','Bearer '+user.token);
    return original(input,{...init,headers}).then(response=>{if(response.status===401){clear();location.href='login.html'}return response});
  };
  async function request(path,opts={}){
    const response=await fetch(api+path,{...opts,headers:{'Content-Type':'application/json',...(opts.headers||{})}});
    let data;try{data=await response.json()}catch{data={message:'Request failed ('+response.status+')'}}
    if(!response.ok)throw Error(data.message||data.error||'Request failed ('+response.status+')');return data;
  }
  function requireRole(role){const user=session();if(!user?.token||user.role!==role){location.replace('login.html');return null}return user}
  window.Votezy={session,save,clear,logout,request,requireRole};
})();