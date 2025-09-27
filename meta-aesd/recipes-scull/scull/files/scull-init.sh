#!/bin/sh
### BEGIN INIT INFO
# Provides:          scull
# Required-Start:    $local_fs $network $remote_fs
# Required-Stop:
# Default-Start:     2 3 4 5
# Default-Stop:
# Short-Description: Load scull kernel modules
### END INIT INFO

case "$1" in
  start)
    echo "Loading kernel modules..."

    # Load modules
    modprobe hello
    insmod /lib/modules/$(uname -r)/extra/faulty.ko
    modprobe scull
    
    # Create device nodes
    scull_major=$(awk '$2=="scull" {print $1}' /proc/devices)
    mknod /dev/scull c $scull_major 0
    
    faulty_major=$(awk '$2=="faulty" {print $1}' /proc/devices)
    mknod /dev/faulty c $faulty_major 0
    
    echo "Modules loaded successfully"
    ;;
  stop)
    rmmod scull
    rmmod faulty
    rmmod hello
    ;;
  *)
    echo "Usage: $0 {start|stop}"
    exit 1
    ;;
esac

exit 0
