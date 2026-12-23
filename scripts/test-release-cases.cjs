// Real-storage test: refuses to fill any AVD except the disposable fixture named below.
const fs=require('node:fs'),path=require('node:path'),cp=require('node:child_process');
const root=path.resolve(__dirname,'..');
const [mode='empty',label=mode,serial='emulator-5556',adb='adb']=process.argv.slice(2);
if(!['empty','storage'].includes(mode)||!/^[a-zA-Z0-9_-]+$/.test(label))throw Error('Invalid case/label');
const call=(...args)=>cp.execFileSync(adb,['-s',serial,...args],{encoding:'utf8',windowsHide:true,timeout:180000,maxBuffer:8*1024*1024});
const sh=(...args)=>call('shell',...args);
const avd=call('emu','avd','name').split(/\r?\n/).find(s=>s.trim()&&s.trim()!=='OK')?.trim();
if(avd!=='LTDD_A14_Cases')throw Error('Refusing storage/reset operations on AVD '+avd);
const pkg='vn.edu.vhu.ltdd.a14test',filler='/data/local/tmp/ltdd-a14-storage-fill.bin',tailFiller='/data/local/tmp/ltdd-a14-storage-tail.bin';
function disk(){const line=sh('df','-k','/data').trim().split(/\r?\n/).pop().trim().split(/\s+/);const r={totalKiB:Number(line[1]),usedKiB:Number(line[2]),availableKiB:Number(line[3])};if(!Number.isFinite(r.availableKiB)||r.totalKiB>12*1024*1024)throw Error('Unexpected data partition: '+JSON.stringify(r));return r;}
const outDir=path.join(root,'build/release-cases');fs.mkdirSync(outDir,{recursive:true});
call('install','-r',path.join(root,'app/build/outputs/apk/release/app-release.apk'));
call('install','-r',path.join(root,'build/release-probe/probe.apk'));
sh('rm','-f',filler,tailFiller);sh('pm','clear',pkg);
let output='',ended=false,child,waiters=[];
const awaitToken=(token,timeout=180000)=>new Promise((resolve,reject)=>{
 if(output.includes(token))return resolve();
 const item={token,resolve,reject,timer:setTimeout(()=>reject(Error('Timeout waiting '+token)),timeout)};waiters.push(item);
});
const report={mode,label,serial,avd,storagePressureApplied:false};
(async()=>{
 try{
  child=cp.spawn(adb,['-s',serial,'shell','am','instrument','-w','-e','case',mode,pkg+'.releaseprobe/.ReleaseCasesProbe'],{windowsHide:true});
  child.stdout.setEncoding('utf8');child.stderr.setEncoding('utf8');
  const done=new Promise((resolve,reject)=>{
   const collect=data=>{output+=data.toString('utf8');for(const w of [...waiters])if(output.includes(w.token)){clearTimeout(w.timer);w.resolve();waiters=waiters.filter(x=>x!==w);}};
   child.stdout.on('data',collect);child.stderr.on('data',collect);child.on('error',reject);
   child.on('close',code=>{ended=true;for(const w of waiters){clearTimeout(w.timer);w.reject(Error('Probe exited before '+w.token));}waiters=[];resolve(code);});
  });
  // Attach a handler immediately so an early probe exit cannot be unhandled.
  done.catch(()=>{});
  if(mode==='storage'){
   await awaitToken('STORAGE_READY');report.beforeFill=disk();
   const drive=path.parse(root).root[0];
   const hostFree=Number(cp.execFileSync('powershell.exe',['-NoProfile','-Command',`(Get-PSDrive -Name '${drive}').Free`],{encoding:'utf8',windowsHide:true}).trim());
   if(hostFree<16*1024**3)throw Error('Need at least 16 GiB free on host before bounded disposable-image fill');
   const count=Math.ceil(report.beforeFill.availableKiB/1024)+16;
   if(count>11000)throw Error('Fill would exceed 11,000 MiB bound');
   report.fillMethod='Real fallocate extents plus bounded dd tail';
   const reserveBytes=Math.max(0,(report.beforeFill.availableKiB-16384)*1024);
   sh('fallocate','-l',String(reserveBytes),filler);report.afterPreallocation=disk();
   const tailCount=Math.ceil(report.afterPreallocation.availableKiB/1024)+8;
   if(tailCount>256)throw Error('Unexpected free-space growth after preallocation; refusing large tail write');
   try{report.fillOutput=sh('dd','if=/dev/zero','of='+tailFiller,'bs=1048576','count='+tailCount);report.fillExit=0;}
   catch(e){report.fillOutput=String(e.stdout||'')+String(e.stderr||'');report.fillExit=e.status;}
   report.onFull=disk();
   if(report.onFull.availableKiB!==0)throw Error('Did not reach real ENOSPC; not counting as full-storage test');
   report.storagePressureApplied=true;
   sh('am','broadcast','-a',pkg+'.probe.GO','-p',pkg);
   await awaitToken('FULL_RESULT_READY');
   const applicationPid=sh('pidof',pkg).trim().split(/\s+/)[0];
   if(!/^\d+$/.test(applicationPid))throw Error('Application process missing after full-storage action');
   report.applicationPid=Number(applicationPid);
   const rawLog=sh('logcat','-d','-t','300','--pid='+applicationPid,'-s','SQLiteDatabase:E','A14_221A010953:E');
   fs.writeFileSync(path.join(outDir,label+'.logcat.txt'),rawLog);
   fs.writeFileSync(path.join(root,'docs',label+'_sqlite.txt'),rawLog.split(/\r?\n/).map(line=>line.length>1000?line.slice(0,1000)+' [synthetic payload truncated; original line length '+line.length+']':line).join('\n'));
   sh('rm','-f',filler,tailFiller);report.afterFree=disk();
   if(report.afterFree.availableKiB<1024)throw Error('Storage was not recovered');
   sh('am','broadcast','-a',pkg+'.probe.RETRY','-p',pkg);
  }
  await awaitToken('CASE_RESULT:',240000);await done;
  const result=output.match(/CASE_RESULT:(\{[^\r\n]+\})/);if(!result)throw Error('No case result');
  report.application=JSON.parse(result[1]);
  for(const match of output.matchAll(/IMAGE_(\w+):([A-Za-z0-9+/=]+)/g))fs.writeFileSync(path.join(root,'docs/minh_chung',label+'_'+match[1]+'.png'),Buffer.from(match[2],'base64'));
  fs.writeFileSync(path.join(root,'docs',label+'.json'),JSON.stringify(report,null,2)+'\n');
  console.log(JSON.stringify({label,passed:report.application.passed,versionCode:report.application.versionCode,availableKiBOnFull:report.onFull?.availableKiB,error:report.application.fieldsOnFull?.edtMaSv.error,emptyError:report.application.fieldsAfter?.edtDiem.error,retrySaved:report.application.retrySaved}));
  if(!report.application.passed)process.exitCode=1;
 }catch(e){console.error(e.message);report.controllerFailure=e.message;const failure=output.match(/CASE_RESULT:(\{[^\r\n]+\})/);if(failure)report.application=JSON.parse(failure[1]);fs.writeFileSync(path.join(root,'docs',label+'.json'),JSON.stringify(report,null,2)+'\n');process.exitCode=1;}
 finally{
  sh('rm','-f',filler,tailFiller);
  if(child&&!ended){sh('am','force-stop',pkg);child.kill();}
  for(const w of waiters)clearTimeout(w.timer);
  fs.writeFileSync(path.join(outDir,label+'.txt'),output);
 }
})().catch(e=>{console.error(e.message);process.exitCode=1;});
