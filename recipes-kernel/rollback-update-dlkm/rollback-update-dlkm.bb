DESCRIPTION = "Rollback update driver for accessing TZ and checking the fuse for current stored ARB index"

LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://${COREBASE}/meta/files/common-licenses/${LICENSE};md5=801f80980d171dd6425610833a22dbe6"

DEPENDS = "virtual/kernel"

PR = "r0"

FILESPATH =+ "${WORKSPACE}:"

SRC_URI = "file://vendor/qcom/opensource/nad-core-kernel/rollback-update"

S = "${UNPACKDIR}/vendor/qcom/opensource/nad-core-kernel/rollback-update"

inherit linux-kernel-base module

KERNEL_VERSION = "${@get_kernelversion_file('${STAGING_KERNEL_BUILDDIR}')}"

do_configure[depends] += "virtual/kernel:do_shared_workdir"

EXTRA_OEMAKE += " \
    TARGET_BOARD=${BASEMACHINE} \
"
do_compile() {
    cd ${S}
    oe_runmake -C ${STAGING_KERNEL_DIR} M=${S} modules
}

do_install() {
    install -d ${D}${libdir}/modules/
    install -m 0755 ${S}/rollback_update.ko ${D}${libdir}/modules/
}

do_strip_and_sign_modules() {

    strip_tool="${STRIP}"
    ${strip_tool} --strip-debug ${D}${libdir}/modules/rollback_update.ko

    export LD_LIBRARY_PATH="${KERNEL_PREBUILT_DISTDIR}"
    if [ -f ${STAGING_KERNEL_BUILDDIR}/signing_key.priv ]; then
        ${STAGING_KERNEL_DIR}/scripts/sign-file sha1 ${STAGING_KERNEL_BUILDDIR}/signing_key.priv ${STAGING_KERNEL_BUILDDIR}/signing_key.x509 ${D}${libdir}/modules/rollback_update.ko
    elif [ -f ${STAGING_KERNEL_BUILDDIR}/certs/signing_key.pem ]; then
        ${STAGING_KERNEL_BUILDDIR}/scripts/sign-file sha1 ${STAGING_KERNEL_BUILDDIR}/certs/signing_key.pem ${STAGING_KERNEL_BUILDDIR}/certs/signing_key.x509 ${D}${libdir}/modules/rollback_update.ko
        bbnote "Signing ${D}${libdir}/modules/ module"
    fi
}

python () {
    bb.build.addtask('do_strip_and_sign_modules', 'do_package', 'do_install', d)
}

RPROVIDES:${PN} += "kernel-module-rollback-update-${KERNEL_VERSION}"

FILES:${PN} += "${libdir}/modules/*"
INSANE_SKIP:${PN} += "buildpaths"
