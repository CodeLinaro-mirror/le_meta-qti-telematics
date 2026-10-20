FILESEXTRAPATHS:prepend := "${THISDIR}/busybox:"

SRC_URI += "\
            file://common.cfg \
            file://0001-Support-both-buffer-mode-and-file-mode.patch \
            file://busybox-syslog-tmpfiles.conf \
"

do_install:append() {
    if [ -f ${D}${sysconfdir}/default/busybox-syslog ]; then
        echo 'OPTIONS="-C300 -O /var/log/messages -R 127.0.0.1:47111 -L"' \
            >> ${D}${sysconfdir}/default/busybox-syslog
    fi

    if [ -f ${D}${systemd_system_unitdir}/busybox-syslog.service ]; then
        sed -i '/^\[Service\]$/a User=system' \
            ${D}${systemd_system_unitdir}/busybox-syslog.service
        sed -i '/^User=system$/a Group=system' \
            ${D}${systemd_system_unitdir}/busybox-syslog.service
        sed -i '/^Group=system$/a RuntimeDirectory=busybox-syslog\nRuntimeDirectoryMode=0755' \
            ${D}${systemd_system_unitdir}/busybox-syslog.service
    fi

    install -d ${D}${sysconfdir}/tmpfiles.d
    install -m 0644 ${UNPACKDIR}/busybox-syslog-tmpfiles.conf \
        ${D}${sysconfdir}/tmpfiles.d/busybox-syslog.conf
}

SRC_URI:append = "${@' file://busybox_utilities_perf.cfg' if d.getVar('PERFORMANCE_BUILD') == '1' else ''}"
FILES:${PN}-syslog += "${sysconfdir}/tmpfiles.d/busybox-syslog.conf"

ERROR_QA:remove = "patch-status"
