# Recipe created by recipetool
# This is the basis of a recipe and may need further editing in order to be fully functional.
# (Feel free to remove these comments when editing.)

# WARNING: the following LICENSE and LIC_FILES_CHKSUM values are best guesses - it is
# your responsibility to verify that the values are complete and correct.
#
# The following license files were not able to be identified and are
# represented as "Unknown" below, you will need to check them yourself:
#   LICENSE
#LICENSE = "Unknown"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://LICENSE;md5=f098732a73b5f6f3430472f5b094ffdb"

SRC_URI = "git://github.com/cu-ecen-aeld/assignment-7-imeshsps;protocol=https;branch=master \
           file://scull-init.sh"

# Modify these as desired
PV = "1.0+git${SRCPV}"
SRCREV = "95cf90b5191af94e5184827c30dbdd419dc10f2e"
#SRCREV = "${AUTOINC}"

S = "${WORKDIR}/git"

inherit module update-rc.d

# Completely skip patching since it's already applied in the repo
do_patch[disabled] = "1"

#EXTRA_OEMAKE:append:task-install = " -C ${STAGING_KERNEL_DIR} M=${S}"
#EXTRA_OEMAKE += "KERNELDIR=${STAGING_KERNEL_DIR}"

# Custom compile: build both scull and misc-modules
do_compile() {
    oe_runmake -C ${STAGING_KERNEL_DIR} M=${S}/scull modules
    oe_runmake -C ${STAGING_KERNEL_DIR} M=${S}/misc-modules modules
}

# Build only scull and misc-modules directories
# This patch should already be applied (0001-modified-makefile.patch)

# Pass kernel build dir and module source dir for proper compilation
#EXTRA_OEMAKE = " -C ${STAGING_KERNEL_DIR} M=${S}/scull"


# Install modules (.ko files) into kernel modules directory
do_install() {
    install -d ${D}${base_libdir}/modules/${KERNEL_VERSION}/extra
    # Install scull modules
    install -m 0644 ${S}/scull/*.ko ${D}${base_libdir}/modules/${KERNEL_VERSION}/extra/
    install -m 0644 ${S}/misc-modules/*.ko ${D}${base_libdir}/modules/${KERNEL_VERSION}/extra/
}

# Install the init script and register it
INITSCRIPT_NAME = "scull-init.sh"
INITSCRIPT_PARAMS = "defaults"

do_install:append() {
    install -d ${D}${sysconfdir}/init.d
    install -m 0755 ${WORKDIR}/scull-init.sh ${D}${sysconfdir}/init.d/scull-init.sh
}

# Make sure the init script is installed and enabled
FILES:${PN} += "${sysconfdir}/init.d/scull-init.sh"
