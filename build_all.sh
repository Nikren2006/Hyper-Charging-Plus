#!/system/bin/sh
set -e
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
MODULE_NAME="hypercharging"
OUT_ZIP="$SCRIPT_DIR/releases/HyperCharging_v2.1.zip"
TMPDIR="$(mktemp -d)/module"

mkdir -p "$SCRIPT_DIR/releases"
rm -rf "$TMPDIR"
mkdir -p "$TMPDIR/config"

# Copy module files
cp "$SCRIPT_DIR/Module.prop" "$TMPDIR/"
cp "$SCRIPT_DIR/Customize.sh" "$TMPDIR/"
cp "$SCRIPT_DIR/Service.sh" "$TMPDIR/"
cp "$SCRIPT_DIR/uninstall.sh" "$TMPDIR/"
cp "$SCRIPT_DIR/update-binary" "$TMPDIR/"
cp "$SCRIPT_DIR/updater-script" "$TMPDIR/"
cp "$SCRIPT_DIR/config/thermal_tiers.cfg" "$TMPDIR/config/"
cp "$SCRIPT_DIR/system.prop" "$TMPDIR/" 2>/dev/null || true
cp "$SCRIPT_DIR/game_list.sh" "$TMPDIR/" 2>/dev/null || true

# Copy APK if built
if [ -f "$SCRIPT_DIR/app/build/out/HyperChargingService.apk" ]; then
  mkdir -p "$TMPDIR/system/app/HyperChargingService"
  cp "$SCRIPT_DIR/app/build/out/HyperChargingService.apk" "$TMPDIR/system/app/HyperChargingService/HyperChargeService.apk"
fi

# Add assets from webview_settings.html to assets/webview_settings.html inside APK if APK exists
if [ -f "$SCRIPT_DIR/app/build/out/HyperChargingService.apk" ]; then
  APK="$TMPDIR/system/app/HyperChargingService/HyperChargeService.apk"
  if command -v zip >/dev/null 2>&1; then
    zip -j "$APK" "$SCRIPT_DIR/webview_settings.html" || true
  fi
fi

cd "$TMPDIR"
zip -r "$OUT_ZIP" . -x "*.DS_Store"

echo "✓ Module packed: $OUT_ZIP"
