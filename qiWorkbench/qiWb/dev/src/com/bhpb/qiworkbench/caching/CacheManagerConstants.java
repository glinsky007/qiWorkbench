/*
###########################################################################
# qiWorkbench - an extensible platform for seismic interpretation
# This program module Copyright (C) 2006-2008  BHP Billiton Petroleum
#
# This program is free software; you can redistribute it and/or modify it
# under the terms of the GNU General Public License Version 2 as published
# by the Free Software Foundation.
#
# This program is distributed in the hope that it will be useful, but WITHOUT
# ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
# FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more
# details.
#
# You should have received a copy of the GNU General Public License along
# with this program; if not, write to the Free Software Foundation, Inc.,
# 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA or visit the
# link http://www.gnu.org/licenses/gpl.txt.
#
# PLEASE NOTE:  One or more BHP Billiton patents or patent applications may
# cover this software or its use. BHP Billiton hereby grants a limited,
# personal, irrevocable, perpetual, royalty-free license under such patents
# but only for things you are allowed to do under the terms of the General
# Public License.  All other rights are expressly reserved.
#
# To contact BHP Billiton about this software you can e-mail
# info@qiworkbench.org or visit http://qiworkbench.org to learn more.
###########################################################################
*/

package com.bhpb.qiworkbench.caching;

/**
 * Constants used within the Cache Manager
 *
 * @author Gil Hansen
 * @version 1.0
 */
public class CacheManagerConstants {
    /**
     * Prevent object construction outside of this class.
     */
    private CacheManagerConstants() {}

    /** Cache region names */
    public static final String TRACE_REGION_NAME = "seismicTracesRegion";
    public static final String HORIZON_REGION_NAME = "horizonsRegion";
    public static final String WELL_LOG_REGION_NAME = "wellLogsRegion";

    public static final String JCS_CONFIG_FILE = "/cache.ccf";
}
