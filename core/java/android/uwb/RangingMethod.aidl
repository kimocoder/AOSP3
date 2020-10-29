/*
 * Copyright 2020 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package android.uwb;

/**
 * @hide
 */
@Backing(type="int")
enum RangingMethod {
  /**
   * Single-sided two way ranging (SS-TWR) as defined by IEEE 802.15.4z.
   */
  SINGLE_SIDED_TWO_WAY_RANGING,

  /**
   * Double-sided two way ranging (DS-TWR) as defined by IEEE 802.15.4z.
   */
  DOUBLE_SIDED_TWO_WAY_RANGING,

  /**
   * Time difference of arrival (TDOA) / One way ranging (OWR) as defined by
   * IEEE 802.15.4z.
   */
  TIME_DIFFERENCE_OF_ARRIVAL,
}
