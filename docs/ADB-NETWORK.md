# Turning on network debugging (ADB) on the TV

The PC talks to the TV over the local network with ADB. You do this part yourself, with the remote. Menu names change a little between brands.

1. **Settings → Device Preferences → About**, then press **OK seven times on "Build"**. A message says you are now a developer.
2. Go back to **Device Preferences → Developer options** and turn on **USB debugging** and, if it is there, **Network debugging / ADB over network**.
3. Note the TV's IP address in **Settings → Network** (for example `192.168.1.50`).
4. When the PC connects for the first time, the TV shows **"Allow USB debugging?"**: tick **Always allow from this computer** and press **OK**.

On most Android TV 9 sets, network ADB listens on port **5555** as soon as USB debugging is on.

When you no longer need it, you can turn debugging off again in Developer options. Turn it back on the next time you want to change something.
