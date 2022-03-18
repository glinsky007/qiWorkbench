//
// gwSeismicLib - a devkit for a 2D seismic viewer
// This program module Copyright (C) 2006 G&W Systems Consulting Corp. 
// and distributed by BHP Billiton Petroleum under license. 
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License Version 2 as as published 
// by the Free Software Foundation.
// 
// This program is distributed in the hope that it will be useful, 
// but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
// or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for 
// more details.
// 
// You should have received a copy of the GNU General Public License along with 
// this program; if not, write to the Free Software Foundation, Inc., 
// 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
// or visit the link http://www.gnu.org/licenses/gpl.txt.
//
// To contact BHP Billiton about this software you can e-mail info@qiworkbench.org
// or visit http://qiworkbench.org to learn more.
//
package com.gwsys.seismic.indexing;

import java.util.Vector;

/**
 * Defines the contents to descripte the segy header data.
 * There are only two header parts in Segy Data: Textual and binary.
 * 
 */
public class SegyHeaderFormat {
	/**
	 * SEGY ASCII header type.
	 */
	public static final int EBCDIC_HEADER = 0;

	/**
	 * SEGY Binary header type.
	 */
	public static final int BINARY_HEADER = 1;

	//local variables
	private int format, size;

	private Vector headerFields;
	/**
	 * @param format -
	 *            header format ID: EBCDIC or BINARY.
	 * @param size -
	 *            the length of this header in bytes.
	 */
	public SegyHeaderFormat(int format, int size) {
		headerFields = new Vector();
		this.format = format;
		this.size = size;
	}

	/**
	 * 
	 * Returns a vector holding all fields.
	 * @return a vector holding all fields.
	 */
	public Vector getHeaderFields() {
		return headerFields;
	}

	@SuppressWarnings("unchecked")
	public void addFieldDescription(SegyBinaryEntry fieldDesc) {
		headerFields.add(fieldDesc);
	}

	/**
	 * Returns the type of header : EBCDIC or BINARY.
	 * @return the type of header : EBCDIC or BINARY.
	 */
	public int getType() {
		return format;
	}

	/**
	 * Returns the length of this header in bytes.
	 * @return the length of this header in bytes.
	 */
	public int getLength() {
		return size;
	}

}
