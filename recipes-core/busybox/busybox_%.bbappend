FILESEXTRAPATHS:prepend := "${THISDIR}/busybox:"

SRC_URI += "\
            file://common.cfg \
            file://0001-Support-both-buffer-mode-and-file-mode.patch \
"

do_install:append() {
    if [ -f ${D}${sysconfdir}/default/busybox-syslog ]; then
        echo 'OPTIONS="-C300 -O /var/log/messages -R 127.0.0.1:47111 -L"' \
            >> ${D}${sysconfdir}/default/busybox-syslog
    fi
}

SRC_URI:append = "${@' file://busybox_utilities_perf.cfg' if d.getVar('PERFORMANCE_BUILD') == '1' else ''}"

ERROR_QA:remove = "patch-status"
