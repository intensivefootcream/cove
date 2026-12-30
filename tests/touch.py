"""Small test driver for the disposable Android emulator in CI."""
import subprocess as sp, sys, re, json, time, xml.etree.ElementTree as ET
def adb(*args):
    return sp.check_output(['adb', *args])
def tap(label,percent=None):
    for attempt in range(3):
        time.sleep(0.7)
        adb('shell','uiautomator','dump','/data/local/tmp/ui.xml')
        xml=adb('exec-out','cat','/data/local/tmp/ui.xml')
        open('captures/view.xml','wb').write(xml)
        nodes=ET.fromstring(xml).iter('node')
        for n in nodes:
            if label not in (n.get('content-desc'),n.get('text')):continue
            a,b,c,d=map(int,re.findall(r'\d+',n.get('bounds')))
            y=str((b+d)//2)
            print(label,a,b,c,d,flush=True)
            if percent is None:
                adb('shell','input','tap',str((a+c)//2),y)
            else:
                adb('shell','input','swipe',str((a+c)//2),y,str(int(a+percent*(c-a))),y,'360')
            return
    raise ValueError(label)
def state():
    time.sleep(1)
    data=adb('exec-out','run-as','io.github.intensivefootcream.cove','cat','shared_prefs/cove.xml')
    mix=json.loads(ET.fromstring(data).find("./string[@name='mix']").text)
    print(mix,flush=True)
    return mix
if sys.argv[1]!='test':
    tap(sys.argv[1])
else:
    tap('Mixes')
    tap('First five')
    tap('Mute Brown noise')
    tap('Pine wind level',.81)
    m=state()
    assert m['s']==2 and m['c']==0 and m['b']==0 and m['n']>70
    open('captures/muted.png','wb').write(adb('exec-out','screencap','-p'))
    tap('Brown noise')
    tap('White')
    m=state()
    assert m['b']==0 and m['c']==2 and m['s']==2 and m['n']>70
    tap('Unmute White noise')
    assert state()['b']==47
    tap('Solo White noise')
    assert state()['solo']==0
    tap('White noise')
    tap('Brown')
    m=state()
    assert m['c']==0 and m['b']==47 and m['solo']==0
    tap('Exit solo')
    assert state()['solo']==-1
