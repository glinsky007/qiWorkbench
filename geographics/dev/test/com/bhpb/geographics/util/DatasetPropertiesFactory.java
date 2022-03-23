/*
###########################################################################
# This program module Copyright (C) 2008 BHP Billiton Petroleum
#
# This library is free software; you can redistribute it and/or modify it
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
package com.bhpb.geographics.util;

import com.bhpb.geoio.filesystems.FileSystemConstants.GeoDataOrder;
import com.bhpb.geoio.filesystems.metadata.SeismicFileMetadata;
import com.bhpb.geoio.filesystems.properties.HorizonProperties;
import com.bhpb.geoio.filesystems.properties.SeismicProperties;

/**
 * Factor for creation of various DatasetProperties instances used to test the
 * associated controller and view functionality.
 */
public class DatasetPropertiesFactory {

    public static SeismicProperties createTestSeismicProperties(GeoDataOrder orientation) {
        return createTestSeismicProperties(orientation, 4);
    }

    /**
     * Create the default DatasetProperties for the test metadata created by
     * {@link MetadataFactory.createTestMetaData()}
     */
    public static SeismicProperties createTestSeismicProperties(GeoDataOrder orientation, int maxKeys) {
        SeismicFileMetadata metadata = MetadataFactory.createTestSeismicMetadata(orientation, maxKeys);

        SeismicProperties seismicProperties = new SeismicProperties(metadata);
        seismicProperties.setSummary(SummaryFactory.createTestSummary(metadata));

        return seismicProperties;
    }

    public static HorizonProperties createTestEventProperties() {
        SeismicFileMetadata metadata = MetadataFactory.createTestSeismicMetadataWithHorizons();

        HorizonProperties eventProperties = new HorizonProperties(metadata);
        eventProperties.setSummary(SummaryFactory.createTestSummary(metadata));

        return eventProperties;
    }
}
