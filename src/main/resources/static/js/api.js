// Same-origin: these files live inside Spring Boot's src/main/resources/static,
// so the session cookie (JSESSIONID) is sent automatically and no CORS setup is needed.
const API = "/api";


async function api(path, method="GET", body){

  const res = await fetch(API + path, {
    method,
    credentials: "same-origin",
    headers: {"Content-Type":"application/json"},
    body: body ? JSON.stringify(body) : undefined
  });

  const text = await res.text();

  let data = null;

  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = text;
  }

  if (!res.ok) {
    throw new Error(
      (data && typeof data === "object" && data.message)
        ? data.message
        : "Already Booked.Please select other dates."
    );
  }

  return data;
}


const Auth = {
  // Asks the server who is logged in; redirects to login if the session is missing or the role is wrong.
  async guard(role){
    try{
      const u = await api("/auth/me");
      if(role && u.role !== role){ location.href = "index.html"; return null; }
      return u;
    }catch{ location.href = "index.html"; return null; }
  },
  async logout(){ try{ await api("/auth/logout","POST"); }catch{} location.href = "index.html"; }
};

function toast(text, ok=false){
  let m = document.getElementById("msg");
  if(!m){ m = document.createElement("div"); m.id = "msg"; document.body.appendChild(m); }
  m.className = ok ? "good" : "err"; m.textContent = text; m.style.display = "block";
  clearTimeout(m._t); m._t = setTimeout(()=> m.style.display = "none", 3500);
}
const esc = s => String(s ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const today = () => { const d = new Date(); d.setMinutes(d.getMinutes()-d.getTimezoneOffset()); return d.toISOString().split("T")[0]; };
const nDays = (a,b) => Math.round((new Date(b)-new Date(a))/86400000) + 1;