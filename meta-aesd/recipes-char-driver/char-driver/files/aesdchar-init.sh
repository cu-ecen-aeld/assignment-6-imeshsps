#!/bin/sh
### BEGIN INIT INFO
# Provides:          aesdchar
# Required-Start:    $remote_fs $syslog
# Required-Stop:     $remote_fs $syslog
# Default-Start:     2 3 4 5
# Default-Stop:      0 1 6
# Short-Description: Load/unload AESD char driver
### END INIT INFO

case "$1" in
  start)
    echo "Loading aesdchar module..."
    /usr/sbin/aesdchar_load
    ;;
  stop)
    echo "Unloading aesdchar module..."
    /usr/sbin/aesdchar_unload
    ;;
  restart)
    $0 stop
    $0 start
    ;;
  *)
    echo "Usage: $0 {start|stop|restart}"
    exit 1
    ;;
esac

exit 0
