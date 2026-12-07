SUMMARY = "Diagnostic Log and Trace"
DESCRIPTION = "This component provides a standardised log and trace interface, \
based on the standardised protocol specified in the AUTOSAR standard 4.0 DLT. \
This component can be used by COVESA components and other applications as \
logging facility providing: \
- the DLT shared library \
- the DLT daemon, including startup scripts \
- the DLT daemon adaptors- the DLT client console utilities \
- the DLT test applications"
HOMEPAGE = "https://www.covesa.global/"
SECTION = "console/utils"
LICENSE = "MPL-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=8184208060df880fe3137b93eb88aeea"

DEPENDS = "zlib gzip-native json-c logd"

SRC_URI = "git://github.com/COVESA/${BPN}.git;protocol=https;branch=master \
           file://0004-Modify-systemd-config-directory.patch \
           file://544.patch \
           file://567.patch \
           file://0001-Modify-dlt-logd-converter-to-support-linux.patch \
           file://0001-power_selinux_issue_fix.patch \
           file://0003-Set-default-loglevel-to-error.patch \
           file://0010-dlt_user-cooperative-shutdown-of-segmented-thread.patch \
           file://0001-dlt-logstorage-fix-delimiter-handling-when-building-.patch \
           file://dlt-system.conf \
           file://dlt.conf \
           file://dlt-log-levels.conf \
           file://dlt_logstorage.conf \
           file://dlt-logd-converter.service \
           file://change-dlt-socket-permissions-to-660.patch \
           "
SRCREV = "0f2d4cfffada6f8448a2cb27995b38eb4271044f"

PACKAGECONFIG ?= "${@bb.utils.contains('DISTRO_FEATURES', 'systemd', ' systemd systemd-watchdog systemd-journal ', '', d)} \
 dlt-examples dlt-adaptor dlt-adaptor-stdin dlt-adaptor-udp dlt-console \
 dlt-system dlt-filetransfer dlt-logd-converter"
# dlt-dbus

# General options
PACKAGECONFIG[dlt-examples] = "-DWITH_DLT_EXAMPLES=ON,-DWITH_DLT_EXAMPLES=OFF"

# Linux options
PACKAGECONFIG[systemd] = "-DWITH_SYSTEMD=ON,-DWITH_SYSTEMD=OFF -DWITH_DLT_SYSTEM=OFF,systemd"
PACKAGECONFIG[systemd-watchdog] = "-DWITH_SYSTEMD_WATCHDOG=ON,-DWITH_SYSTEMD_WATCHDOG=OFF,systemd,libsystemd"
PACKAGECONFIG[systemd-journal] = "-DWITH_SYSTEMD_JOURNAL=ON,-DWITH_SYSTEMD_JOURNAL=OFF,systemd,libsystemd"
PACKAGECONFIG[dlt-dbus] = "-DWITH_DLT_DBUS=ON,-DWITH_DLT_DBUS=OFF,dbus,dbus-lib"
PACKAGECONFIG[udp-connection] = "-DWITH_UDP_CONNECTION=ON,-DWITH_UDP_CONNECTION=OFF"

# Command line options
PACKAGECONFIG[dlt-system] = "-DWITH_DLT_SYSTEM=ON,-DWITH_DLT_SYSTEM=OFF"
PACKAGECONFIG[dlt-logd-converter] = "-DWITH_DLT_ADAPTOR=ON,-DWITH_DLT_ADAPTOR=OFF"
PACKAGECONFIG[dlt-adaptor] = "-DWITH_DLT_ADAPTOR=ON,-DWITH_DLT_ADAPTOR=OFF"
PACKAGECONFIG[dlt-adaptor-stdin] = "-DWITH_DLT_ADAPTOR_STDIN=ON,-DWITH_DLT_ADAPTOR_STDIN=OFF"
PACKAGECONFIG[dlt-adaptor-udp] = "-DWITH_DLT_ADAPTOR_UDP=ON,-DWITH_DLT_ADAPTOR_UDP=OFF"
PACKAGECONFIG[dlt-filetransfer] = "-DWITH_DLT_FILETRANSFER=ON,-DWITH_DLT_FILETRANSFER=OFF"
PACKAGECONFIG[dlt-console] = "-DWITH_DLT_CONSOLE=ON,-DWITH_DLT_CONSOLE=OFF"

inherit autotools gettext cmake pkgconfig systemd

# -DWITH_DLT_COREDUMPHANDLER=ON this feature is too experimental, disable for now
#FILES:${PN} += "${libdir}/sysctl.d"
EXTRA_OECMAKE += "-DWITH_DLT_LOGSTORAGE_GZIP=ON -DWITH_EXTENDED_FILTERING=ON -DDLT_USER=dlt -DSYSTEMD_UNITDIR=${systemd_system_unitdir} \
                  -DWITH_DLT_USE_IPv6=OFF -DWITH_DLT_SYSTEM=ON -DWITH_DLT_ADAPTOR=ON -DDLT_IPC='UNIX_SOCKET' \
                  -DWITH_DLT_LOG_LEVEL_APP_CONFIG=ON"

EXTRA_OECMAKE += "-DCMAKE_POLICY_VERSION_MINIMUM=3.5"

PACKAGES += "${PN}-systemd"
SYSTEMD_PACKAGES = "${PN} ${PN}-systemd"
SYSTEMD_SERVICE:${PN} = " ${@bb.utils.contains('PACKAGECONFIG', 'systemd', 'dlt.service', '', d)} \
                          ${@bb.utils.contains('PACKAGECONFIG', 'systemd dlt-system', 'dlt-system.service', '', d)} \
                          ${@bb.utils.contains('PACKAGECONFIG', 'systemd dlt-logd-converter', 'dlt-logd-converter.service', '', d)} \
                          ${@bb.utils.contains('PACKAGECONFIG', 'systemd dlt-dbus', 'dlt-dbus.service', '', d)}"
SYSTEMD_AUTO_ENABLE:${PN} = "enable"
SYSTEMD_SERVICE:${PN}-systemd = " \
    ${@bb.utils.contains('PACKAGECONFIG', 'systemd dlt-adaptor-udp', 'dlt-adaptor-udp.service', '', d)} \
    ${@bb.utils.contains('PACKAGECONFIG', 'systemd dlt-examples', 'dlt-example-user.service', '', d)} \
    ${@bb.utils.contains('PACKAGECONFIG', 'systemd dlt-examples dlt-console', 'dlt-receive.service', '', d)} \
"
SYSTEMD_AUTO_ENABLE:${PN}-systemd = "disable"

FILES:${PN}-doc += "${datadir}/dlt-filetransfer"

do_install:append() {
    rm -f ${D}${bindir}/dlt-test-*
    install -m 0644 ${UNPACKDIR}/dlt-system.conf ${D}${sysconfdir}/dlt-system.conf
    install -m 0644 ${UNPACKDIR}/dlt-logd-converter.service ${D}${systemd_unitdir}/system/dlt-logd-converter.service
    install -m 0644 ${UNPACKDIR}/dlt.conf ${D}${sysconfdir}/dlt.conf
    install -m 0644 ${UNPACKDIR}/dlt-log-levels.conf ${D}${sysconfdir}/dlt-log-levels.conf
    install -m 0644 ${UNPACKDIR}/dlt_logstorage.conf ${D}${sysconfdir}/dlt_logstorage.conf

    chmod 644 ${D}${sysconfdir}/dlt_gateway.conf
    chmod 644 ${D}${sysconfdir}/dlt-logd-converter.conf
 
    install -d -m 0777 ${D}/data/dltlogs/
    install -m 0644 ${UNPACKDIR}/dlt_logstorage.conf ${D}/data/dltlogs/
}

FILES:${PN} += "/data/dltlogs/"
BBCLASSEXTEND = "nativesdk"

inherit useradd

USERADD_PACKAGES = "${PN}"
USERADD_PARAM:${PN} += "-u 3022 -s /sbin/nologin -U dlt;"
