SUMMARY = "AESD character driver and server"
DESCRIPTION = "Builds aesd-char-driver kernel module and server daemon"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=8ed1a118f474eea5e159b560c339329b"

# Include both git repo AND files from files/ directory
SRC_URI = "git://github.com/cu-ecen-aeld/assignments-3-and-later-imeshsps;protocol=https;branch=main \
           file://aesdsocket-start-stop \
           file://aesdchar_load \
           file://aesdchar_unload \
           file://aesdchar-init.sh"

PV = "1.0+git${SRCPV}"
SRCREV = "b5ec6344ad3c17ca7b5310f099af314423284e96"
S = "${WORKDIR}/git"

inherit module update-rc.d

DEPENDS = "virtual/kernel"

do_compile() {
    # Build kernel module
    oe_runmake -C ${STAGING_KERNEL_DIR} M=${S}/aesd-char-driver modules
    
    # === DEBUGGING OUTPUT ===
    bbnote "=== SOCKET SERVER COMPILATION DEBUG ==="
    bbnote "Source directory: ${S}/server"
    bbnote "Current working directory: $(pwd)"
    bbnote "Files in server directory:"
    ls -la ${S}/server || bbnote "Could not list server directory"
    
    if [ -f "${S}/server/Makefile" ]; then
        bbnote "=== Content of server Makefile ==="
        cat ${S}/server/Makefile
        bbnote "=== End of Makefile ==="
    else
        bberror "Makefile not found in ${S}/server/"
    fi
    
    if [ -f "${S}/server/aesdsocket.c" ]; then
        bbnote "=== Checking aesdsocket.c for USE_AESD_CHAR_DEVICE ==="
        grep -n "USE_AESD_CHAR_DEVICE" ${S}/server/aesdsocket.c || bbnote "No USE_AESD_CHAR_DEVICE found in source"
        bbnote "=== First few lines of aesdsocket.c ==="
        head -20 ${S}/server/aesdsocket.c
    else
        bberror "aesdsocket.c not found in ${S}/server/"
    fi
    
    bbnote "Compilation environment:"
    bbnote "CC = ${CC}"
    bbnote "CFLAGS = ${CFLAGS}"
    bbnote "LDFLAGS = ${LDFLAGS}"
    
    bbnote "Attempting compilation with verbose output..."
    
    # Build userspace server with explicit debugging
    cd ${S}/server
    
    # First, try manual compilation to see what happens
    bbnote "=== Manual compilation test ==="
    ${CC} -DUSE_AESD_CHAR_DEVICE=1 ${CFLAGS} -c aesdsocket.c -o aesdsocket.o -v || bberror "Manual compilation failed"
    ${CC} aesdsocket.o ${LDFLAGS} -o aesdsocket -lpthread || bberror "Manual linking failed"
    
    # Verify the binary was created
    if [ -f "aesdsocket" ]; then
        bbnote "Binary created successfully"
        file aesdsocket
        
        # Check if USE_AESD_CHAR_DEVICE was defined by looking for timestamp strings
        if strings aesdsocket | grep -q "timestamp:"; then
            bbwarn "WARNING: Binary contains timestamp strings - USE_AESD_CHAR_DEVICE may not be working"
        else
            bbnote "Good: No timestamp strings found in binary"
        fi
        
        if strings aesdsocket | grep -q "/dev/aesdchar"; then
            bbnote "Good: Found /dev/aesdchar in binary"
        else
            bbwarn "WARNING: /dev/aesdchar not found in binary"
        fi
    else
        bberror "Binary was not created"
    fi
    
    bbnote "=== COMPILATION DEBUG COMPLETE ==="
}

do_install() {
    # Install kernel module
    install -d ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra
    install -m 0644 ${S}/aesd-char-driver/aesdchar.ko ${D}${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/
    
    # Install server binary
    install -d ${D}${bindir}
    install -m 0755 ${S}/server/aesdsocket ${D}${bindir}/
    
    # Install scripts from files/ directory (these come from WORKDIR, not S)
    install -d ${D}${sbindir}
    install -m 0755 ${WORKDIR}/aesdchar_load ${D}${sbindir}/
    install -m 0755 ${WORKDIR}/aesdchar_unload ${D}${sbindir}/
    
    # Install init script from files/ directory
    install -d ${D}${sysconfdir}/init.d
    install -m 0755 ${WORKDIR}/aesdchar-init.sh ${D}${sysconfdir}/init.d/
    
    # Install socket start/stop script
    install -m 0755 ${WORKDIR}/aesdsocket-start-stop ${D}${sysconfdir}/init.d/
}

FILES:${PN} += "${nonarch_base_libdir}/modules/${KERNEL_VERSION}/extra/aesdchar.ko"
FILES:${PN} += "${bindir}/aesdsocket"
FILES:${PN} += "${sbindir}/aesdchar_load ${sbindir}/aesdchar_unload"
FILES:${PN} += "${sysconfdir}/init.d/aesdchar-init.sh"
FILES:${PN} += "${sysconfdir}/init.d/aesdsocket-start-stop"

# Proper init script configuration
INITSCRIPT_NAME = "aesdchar-init.sh"
INITSCRIPT_PARAMS = "defaults 99"

KERNEL_MODULE_AUTOLOAD += "aesdchar"