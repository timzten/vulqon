# Diagram format

Save uncompressed XML with the `.drawio` extension. One `<diagram>` is one process: `name` is used to start it, `id` is used to link to it.

## Complete example

```xml
<mxfile>
  <diagram id="count-to-limit" name="Count to limit">
    <mxGraphModel>
      <root>
        <mxCell id="0"/>
        <mxCell id="1" parent="0"/>

        <object label="Start" type="start" id="count-start">
          <mxCell style="html=1;whiteSpace=wrap;shape=mxgraph.flowchart.start_2;strokeWidth=2;strokeColor=light-dark(#278A58, #6FD4A0);fillColor=light-dark(#3DB87A, #2E9A63);fontSize=12;fontStyle=1;fontFamily=Helvetica;fontColor=#FFFFFF;" vertex="1" parent="1">
            <mxGeometry x="375" y="55" width="50" height="50" as="geometry"/>
          </mxCell>
        </object>

        <object label="Increment Counter" type="task" className="com.example.tasks.IncrementCounter" data="" id="count-increment">
          <mxCell style="rounded=1;whiteSpace=wrap;html=1;absoluteArcSize=1;arcSize=12;strokeWidth=2;strokeColor=light-dark(#2A55B8, #6C8EEF);fillColor=light-dark(#3B6FE0, #3560C4);fontSize=13;fontStyle=1;fontFamily=Helvetica;fontColor=#FFFFFF;spacing=8;" vertex="1" parent="1">
            <mxGeometry x="335" y="185" width="130" height="70" as="geometry"/>
          </mxCell>
        </object>

        <object label="Limit reached?" type="decision" id="count-check">
          <mxCell style="html=1;whiteSpace=wrap;shape=mxgraph.flowchart.decision;strokeWidth=2;strokeColor=light-dark(#C98A0F, #F5B83D);fillColor=light-dark(#F5B83D, #D99A1E);fontSize=12;fontStyle=1;fontFamily=Helvetica;fontColor=#1B1F24;" vertex="1" parent="1">
            <mxGeometry x="360" y="320" width="80" height="80" as="geometry"/>
          </mxCell>
        </object>

        <object label="End" type="end" id="count-end">
          <mxCell style="html=1;whiteSpace=wrap;shape=mxgraph.flowchart.start_2;strokeWidth=4;strokeColor=light-dark(#B03636, #F08A8A);fillColor=light-dark(#E25555, #C94444);fontSize=12;fontStyle=1;fontFamily=Helvetica;fontColor=#FFFFFF;spacing=2;" vertex="1" parent="1">
            <mxGeometry x="375" y="475" width="50" height="50" as="geometry"/>
          </mxCell>
        </object>

        <object label="" condition="" isDefault="false" type="connection" id="count-c1">
          <mxCell style="edgeStyle=orthogonalEdgeStyle;rounded=1;html=1;strokeWidth=2;endArrow=block;endFill=1;exitX=0.5;exitY=1;entryX=0.5;entryY=0;" edge="1" parent="1" source="count-start" target="count-increment">
            <mxGeometry relative="1" as="geometry"/>
          </mxCell>
        </object>
        <object label="" condition="" isDefault="false" type="connection" id="count-c2">
          <mxCell style="edgeStyle=orthogonalEdgeStyle;rounded=1;html=1;strokeWidth=2;endArrow=block;endFill=1;exitX=0.5;exitY=1;entryX=0.5;entryY=0;" edge="1" parent="1" source="count-increment" target="count-check">
            <mxGeometry relative="1" as="geometry"/>
          </mxCell>
        </object>
        <object label="Yes" condition="counter &gt;= limit" isDefault="false" type="connection" id="count-c3">
          <mxCell style="edgeStyle=orthogonalEdgeStyle;rounded=1;html=1;strokeWidth=2;endArrow=block;endFill=1;exitX=0.5;exitY=1;entryX=0.5;entryY=0;" edge="1" parent="1" source="count-check" target="count-end">
            <mxGeometry relative="1" as="geometry"/>
          </mxCell>
        </object>
        <object label="No" condition="" isDefault="true" type="connection" id="count-c4">
          <mxCell style="edgeStyle=orthogonalEdgeStyle;rounded=1;html=1;strokeWidth=2;endArrow=block;endFill=1;exitX=0;exitY=0.5;entryX=0;entryY=0.5;" edge="1" parent="1" source="count-check" target="count-increment">
            <mxGeometry relative="1" as="geometry">
              <Array as="points">
                <mxPoint x="260" y="360"/>
                <mxPoint x="260" y="220"/>
              </Array>
            </mxGeometry>
          </mxCell>
        </object>
      </root>
    </mxGraphModel>
  </diagram>
</mxfile>
```

## Sub-process element

The calling and target processes must be separate diagram pages in the same `.drawio` file. `link` is `data:page/id,` followed by the `id` of the target diagram. Both processes share the same context.

```xml
<object label="Send invoice" type="process" data="" link="data:page/id,send-invoice" id="order-invoice">
  <mxCell style="shape=process;whiteSpace=wrap;html=1;backgroundOutline=1;rounded=1;absoluteArcSize=1;arcSize=12;strokeWidth=2;strokeColor=light-dark(#13766E, #5CCDC4);fillColor=light-dark(#1FA89E, #188A82);fontSize=13;fontStyle=1;fontFamily=Helvetica;fontColor=#FFFFFF;" vertex="1" parent="1">
    <mxGeometry x="135" y="140" width="130" height="70" as="geometry"/>
  </mxCell>
</object>
```

## Attributes

- Every element is an `<object>` with a `type`; shapes without it are ignored.
- `data` (task, process): empty or a JSON object, escaped for XML: `data="{&quot;step&quot;: 2}"`. It overwrites context variables every time the element runs.
- `condition` (connections leaving a decision): an MVEL expression over process variables that returns a boolean. Escape `<`, `>`, `&` and `"` as `&lt;`, `&gt;`, `&amp;`, `&quot;`.
- The first matching condition wins, so keep conditions mutually exclusive.

## Layout

Follow [layout.md](layout.md). The connection styles above are shortened; add the port settings described there.
