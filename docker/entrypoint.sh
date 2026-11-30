#!/bin/sh
# The container's start: the install folder of the instance gets the image's bundles and packages (on
# every start, so that a new image's are installed into the content kept in the volume; the installer
# takes only what is newer), with the Weekender demo site unless STUDIO_DEMO=false; then the instance
# starts in the foreground on port 4502. Arguments go to the launcher.
set -e
cd /opt/sensible-studio
if [ "$STUDIO_DEMO" = "true" ]; then
    bin/studio setup --demo
else
    bin/studio setup
fi
exec bin/studio start -p 4502 "$@"
