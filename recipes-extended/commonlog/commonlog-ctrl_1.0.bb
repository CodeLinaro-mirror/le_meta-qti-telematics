SUMMARY = "Commonlog binary config control tool"
DESCRIPTION = "Administrative tool for inspecting and updating commonlog binary configuration files"
HOMEPAGE = "https://www.codelinaro.org/"
PR = "r1"

LICENSE = "BSD-3-Clause-Clear"
LIC_FILES_CHKSUM = "file://${COMMON_LICENSE_DIR}/${LICENSE};md5=7a434440b651f4a472ca93716d01033a"

FILESPATH =+ "${WORKSPACE}:"

SRC_URI = "file://telematics/platform/oss/commonlog/commonlog-ctrl/"
SRC_DIR = "${WORKSPACE}/telematics/platform/oss/commonlog/commonlog-ctrl"
S = "${UNPACKDIR}/telematics/platform/oss/commonlog/commonlog-ctrl"

DEPENDS = "commonlog-cfglib glib-2.0"
EXTRA_OECONF = "--with-glib"

inherit autotools-brokensep pkgconfig features_check
