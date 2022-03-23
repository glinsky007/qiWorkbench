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
package com.gwsys.seismic.indexing.internal;

import com.gwsys.seismic.indexing.*;

public class SegyIndexItem implements Comparable {
	public IndexKey _key;

	public int[] _offsets;

	public int[] _lengths;

	public SegyIndexItem(IndexKey k, int[] o, int[] l) {
		_key = k;
		_offsets = o;
		_lengths = l;
	}

	public int compareTo(Object o) {
		if (o instanceof SegyIndexItem) {
			return _key.compareTo(((SegyIndexItem) o)._key);
		} else {
			throw new ClassCastException();
		}
	}
}
