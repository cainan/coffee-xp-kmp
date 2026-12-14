// Uses a separate app package; never edits the production app's coffee journal.
const {spawnSync} = require('node:child_process');
const fs = require('node:fs');
const path = require('node:path');
const {DatabaseSync} = require('node:sqlite');
const root = path.resolve(__dirname, '..');
const adbPath = path.join(process.env.USERPROFILE, 'AppData/Local/Android/Sdk/platform-tools/adb.exe');
const pkg = 'com.cso.coffeexp.storecapture';
const user = '0';
function adb(args, input) {
  const r = spawnSync(adbPath, args, {input, maxBuffer: 30*1024*1024, timeout: 30000});
  if (r.status !== 0) throw new Error(String(r.stderr) + String(r.error || ''));
  return r.stdout;
}
function app(args, input) { return adb(['exec-out','run-as',pkg,'--user',user,...args],input); }
const profile = process.env.COFFEEXP_CAPTURE_PROFILE;
if (profile && !['tablet-7','tablet-10'].includes(profile)) throw new Error('Unknown capture profile');
const out = path.join(root,'brand/play-store',profile || 'screenshots','raw');
fs.mkdirSync(out,{recursive:true});
if (process.argv[2] === 'seed') {
  adb(['shell','am','force-stop','--user',user,pkg]);
  const dir = path.join(root,'build/play-store-capture-seed');
  fs.mkdirSync(dir,{recursive:true});
  const file = path.join(dir,'coffeexp.db');
  for (const suffix of ['', '-wal']) {
    try { fs.writeFileSync(file+suffix,app(['cat','databases/coffeexp.db'+suffix])); }
    catch(e) {if (!suffix) throw e;}
  }
  const db = new DatabaseSync(file);
  db.exec('DELETE FROM coffee');
  const insert = db.prepare('INSERT INTO coffee (id,imageUrl,name,roaster,origin,elevation,roastDate,roastLevel,brewingMethod,grindSize,temperature,ratio,brewTime,rating,notes,createdAt,lastModifiedAt) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)');
  const examples = [
    ['Ethiopian Yirgacheffe','Highland Roasters','Yirgacheffe, Ethiopia','1,900–2,200 m','Light','V60 Pour-over','18','94','1:16','3:15',9,'Jasmine on the nose, bright citrus acidity and a sweet, tea-like finish. A cup worth coming back to.'],
    ['Brazilian Cerrado','Sunday Coffee','Minas Gerais, Brazil','1,100 m','Medium','French Press','28','93','1:15','4:00',8,'Milk chocolate, toasted hazelnut and a smooth caramel finish.'],
    ['Colombian Huila','Small Batch Coffee','Huila, Colombia','1,750 m','Medium-light','AeroPress','15','92','1:14','2:00',9,'Red apple sweetness with a rounded body and a hint of cocoa.']
  ];
  examples.forEach((c,i)=>insert.run(i+1,null,...c.slice(0,4),String(Date.parse('2026-12-01T12:00:00Z')),...c.slice(4),String(Date.parse(`2026-12-0${9-i}T12:00:00Z`)),String(Date.parse(`2026-12-0${9-i}T12:00:00Z`))));
  db.exec('PRAGMA wal_checkpoint(TRUNCATE); PRAGMA journal_mode=DELETE');
  db.close();
  adb(['push',file,'/data/local/tmp/coffeexp-store.db']);
  app(['cp','/data/local/tmp/coffeexp-store.db','databases/coffeexp.db']);
  app(['rm','-f','databases/coffeexp.db-wal','databases/coffeexp.db-shm']);
  console.log(String(adb(['shell','am','start','--user',user,'-n',pkg+'/com.cso.coffeexp.MainActivity'])));
} else if (process.argv[2] === 'capture') {
  const file = path.join(out,process.argv[3]+'.png');
  fs.writeFileSync(file,adb(['exec-out','screencap','-p']));
  console.log(file);
}
