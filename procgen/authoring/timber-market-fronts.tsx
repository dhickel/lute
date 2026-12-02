<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="timber-market-fronts" columns="0" tilewidth="250" tileheight="231" tilecount="7">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-leaf-gable-herbalist" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="35" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-leaf-gable-herbalist.png" width="114" height="140" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="7" y="88" width="90" height="45" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-red-tile-bakehouse" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="106" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-red-tile-bakehouse.png" width="154" height="153" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="10" y="89" width="129" height="60" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-blue-scribes-loft" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="37" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-blue-scribes-loft.png" width="154" height="217" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="10" y="146" width="128" height="69" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-deep-gable-cottage" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="66" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-deep-gable-cottage.png" width="114" height="231" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="6" y="181" width="91" height="49" />
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-merchant-weigh-hall" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="122" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-merchant-weigh-hall.png" width="250" height="229" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="12" y="168" width="68" height="45" />
      <object id="2" name="contact" type="foundation" x="78" y="167" width="91" height="57" />
      <object id="3" name="contact" type="foundation" x="170" y="168" width="61" height="45" />
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-green-crosswing" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="175" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-green-crosswing.png" width="227" height="231" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="12" y="178" width="109" height="45" />
      <object id="2" name="contact" type="foundation" x="121" y="173" width="90" height="54" />
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-stairhead-clothier" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="162" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-stairhead-clothier.png" width="216" height="217" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="78" y="156" width="114" height="55" />
      <object id="2" name="contact" type="foundation" x="0" y="205" width="16" height="9" />
      <object id="3" name="contact" type="foundation" x="46" y="207" width="9" height="7" />
      <object id="4" name="contact" type="foundation" x="190" y="208" width="4" height="5" />
      <object id="5" name="contact" type="foundation" x="203" y="208" width="4" height="5" />
    </objectgroup>
  </tile>
</tileset>
