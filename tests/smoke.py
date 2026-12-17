"""Browser smoke test for the local UI and scanner, with a simulated Android bridge.
Run with Python Playwright and Chromium installed. This does not test the native APK.
"""
from pathlib import Path
import json, os
from playwright.sync_api import sync_playwright
root=Path(__file__).resolve().parents[1]/'app/src/main/assets'
catalog=(root/'catalog.json').read_text()
bridge='''window.Native=(()=>{let state='',password='',admin=false,photos={};return {catalog:()=>CAT,readState:()=>state,saveState:x=>(state=x,true),hasPassword:()=>!!password,setPassword:p=>(password=p,true),login:p=>(admin=p===password),isAdmin:()=>admin,logout:()=>{admin=false},changePassword:p=>(password=p,true),camera:()=>{},gallery:()=>{},savePhoto:(id,x)=>(photos[id]=x,true),photo:id=>photos[id]||'',reminder:()=>{}}})();'''.replace('CAT',json.dumps(catalog))
with sync_playwright() as p:
    b=p.chromium.launch(executable_path=os.getenv('CHROMIUM','/usr/bin/chromium'),args=['--no-sandbox'])
    page=b.new_page(viewport={'width':390,'height':844},device_scale_factor=1)
    errors=[];page.on('pageerror',lambda e:errors.append(str(e)))
    import re
    html=re.sub(r'<meta http-equiv="Content-Security-Policy"[^>]*>','',(root/'index.html').read_text()).replace('<link rel="stylesheet" href="style.css">','').replace('<script src="app.js"></script>','')
    page.set_content(html);page.add_style_tag(content=(root/'style.css').read_text());page.evaluate(bridge);page.add_script_tag(content=(root/'app.js').read_text());page.locator('#pw').fill('senha123');page.locator('#pw2').fill('senha123');page.locator('#pwform button[type=submit]').click()
    assert page.locator('h1').inner_text()=='Sua próxima conquista'
    page.locator('nav [data-act="go:missions"]').click();page.locator('[data-act="draw:group"]').click()
    assert page.locator('[data-task]').count()==3
    for box in page.locator('[data-task]').all():box.check()
    page.locator('[data-act=submit]').click();page.locator('[data-act="go:parents"]').click();page.locator('[data-act=login]').click();page.locator('#pw').fill('senha123');page.locator('#pwform button[type=submit]').click();page.locator('[data-act=approve]').click()
    assert page.evaluate('totalPoints()')>0
    page.locator('nav [data-act="go:map"]').click();assert page.locator('.slot').count()==252
    page.locator('[data-act="slot:0"]').click();page.locator('[data-act="identify:0"]').click();page.locator('#findcountry').fill('Afghanistan');page.locator('[data-act="assign:0:AF"]').click();assert page.evaluate('S.slots[0].code')=='AF'
    # Synthetic grid: known gold coating, one blue uncovered flag; no real photo accuracy claim.
    result=page.evaluate('''()=>{let c=document.createElement('canvas');c.width=2520;c.height=360;let ctx=c.getContext('2d');ctx.fillStyle='#d8b48b';ctx.fillRect(0,0,c.width,c.height);ctx.fillStyle='#1952aa';ctx.fillRect(0,0,60,60);let out=warp(c,[[0,0],[1,0],[1,1],[0,1]],2520,360);let r=orangeRatios(out);scan={stage:2,map:c,grid:out,ratios:r,selected:new Set([0])};return [r[0],r[1]]}''')
    assert result[0]<.25 and result[1]>.55,result
    page.evaluate('saveScan()');assert page.evaluate('S.history.length')==1;assert page.evaluate('count()')==1
    page.locator('[data-act="history:0"]').click();assert page.locator('dialog img').count()==2
    page.locator('[data-act=close]').click();page.locator('nav [data-act="go:home"]').click();assert not errors,errors
    print('PASS: setup, 3-task draw, approval, points, 252 slots, name assignment, synthetic scan, photo history; no JS exceptions')
    if os.getenv('SCREENSHOT'):page.screenshot(path=os.environ['SCREENSHOT'])
    b.close()
