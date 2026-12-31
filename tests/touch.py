"""Run the debug-only mixer probe on the disposable emulator."""
import subprocess as sp
pkg = "io.github.intensivefootcream.cove"
output = sp.check_output(["adb","shell","am","instrument","-w",pkg+"/.MixerProbe"],timeout=180)
print(output.decode(),flush=True)

for name in ['muted','library','mixes','timers','break','light','amoled','settings','widgets','live','chime','colors']:
    with open(f"captures/{name}.png","wb") as file:
        sp.run(["adb","exec-out","run-as",pkg,"cat",f"files/{name}.png"],stdout=file)
if b"MIXER PASSED" not in output:
    with open("captures/failure.png","wb") as file:
        sp.run(["adb","exec-out","run-as",pkg,"cat","files/failure.png"],stdout=file)
    raise RuntimeError("The live mixer regression test failed")
