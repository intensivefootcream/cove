"""Run the debug-only mixer probe on the disposable emulator."""
import subprocess as sp
pkg = "io.github.intensivefootcream.cove"
output = sp.check_output(["adb","shell","am","instrument","-w",pkg+"/.MixerProbe"],timeout=120)
print(output.decode(),flush=True)
if b"MIXER PASSED" not in output:
    raise RuntimeError("The live mixer regression test failed")
with open("captures/muted.png","wb") as file:
    sp.run(["adb","exec-out","run-as",pkg,"cat","files/muted.png"],stdout=file,check=True)
with open("captures/library.png","wb") as file:
    sp.run(["adb","exec-out","run-as",pkg,"cat","files/library.png"],stdout=file,check=True)
