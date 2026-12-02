<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="village-yards" tilewidth="280" tileheight="320" tilecount="7" columns="0" objectalignment="bottomleft">
  <grid orientation="orthogonal" width="32" height="32" />
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="village-cottage" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="8" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" type="int" value="51" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/village-cottage.png" width="160" height="192" />
    <objectgroup>
      <object id="1" name="foundation" type="foundation" x="13" y="128" width="126" height="42" />
    </objectgroup>
  </tile>
  <tile id="7">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="4" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/village-flowers.png" width="32" height="32" />
  </tile>
  <tile id="11">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="0" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/village-blooms.png" width="32" height="32" />
  </tile>
  <tile id="15" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="village-guildhall" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="12" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" type="int" value="120" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/village-guildhall.png" width="280" height="320" />
    <objectgroup>
      <object id="1" name="foundation" type="foundation" x="17" y="183" width="205" height="88" />
      <object id="2" name="annex" type="foundation" x="222" y="173" width="32" height="75" />
    </objectgroup>
  </tile>
  <tile id="19" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="village-timber-loft" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="8" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" type="int" value="96" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/village-timber-loft.png" width="192" height="320" />
    <objectgroup>
      <object id="1" name="foundation" type="foundation" x="24" y="212" width="144" height="73" />
    </objectgroup>
  </tile>
  <tile id="23" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="village-handcart" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="6" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/village-handcart.png" width="96" height="64" />
    <objectgroup>
      <object id="1" name="wheels" type="round" x="43" y="54" width="12" height="6">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="19" y="40" width="11" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="27" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="village-laden-cart" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="6" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/village-laden-cart.png" width="96" height="64" />
    <objectgroup>
      <object id="1" name="wheels" type="round" x="43" y="54" width="12" height="6">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="19" y="40" width="11" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
