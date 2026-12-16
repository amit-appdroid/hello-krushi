

var pagestatus = 0;
var paginationindex = 0;
var originalcollection = [];
var QUERY = firebase.firestore().collection('Coupons').orderBy('date', 'desc');
var lastVisible = null;
var SerialNumber = 0;
var UserListTable = document.getElementById('UserListTable');
var NoProduct = document.getElementById('NoProduct');
var NextBt = document.getElementById("next");
var PrevBt = document.getElementById("previous");
var RenderTableBody = document.getElementById('RenderTableBody');

UserListTable.classList.add('d-none');
NoProduct.classList.remove('d-none');

function renderCoupons() {
    pagestatus = 0;
    paginationindex = 0;
    originalcollection = [];
    QUERY = firebase.firestore().collection('Coupons').orderBy('date', 'desc');
    SerialNumber = 0;
    RenderTableBody.innerHTML = '';
    QUERY.limit(10).get().then((querySnapsot) => {
        lastVisible = querySnapsot.docs[querySnapsot.size - 1];
        return querySnapsot.docs.map((doc) => {
            return {
                docid: doc.id,
                serNo: ++SerialNumber,
                ...doc.data()
            }
        })
    }).then((collection) => {
        if (collection.length > 0) {
            UserListTable.classList.remove('d-none');
            NoProduct.classList.add('d-none');
            PrevBt.classList.remove('d-none');
            NextBt.classList.remove('d-none');
            originalcollection[pagestatus] = collection;
            renderTable(originalcollection, pagestatus);
        } else {
            UserListTable.classList.add('d-none');
            NoProduct.classList.remove('d-none');
            PrevBt.classList.add('d-none');
            NextBt.classList.add('d-none');
        }
    })
}


// function renderTable(Data, status) {
//     RenderTableBody.innerHTML = '';
//     Data[status].forEach((data) => {
//         $("#RenderTableBody").append(`
//             <tr id="${data.docid}-remove" style="cursor:pointer;" onclick="clickToOpenUsersForm('${data.docid}')">
//                 <td>${data.serNo}</td>
//                 <td>${data.code}</td>
//                 <td>${data.type}</td>
//                 <td>${data.subType}</td>
//                 <td ${ data.type === 'shop' && data.subType === 'referral' ? '' : 'd-none'}>
//                     <div class="form-check form-switch">
//                         <input class="form-check-input" type="checkbox" ${data.flag === true ? 'checked' : '' } onchange="changetheDocumentFlag('${data.docid}')" role="switch" id="ref-toogle-${data.docid}">
//                         <label class="form-check-label" id="valueToogleFlag" for="ref-toogle-${data.docid}"> ${data.flag === true ? 'Enable' : 'Disable' }</label>
//                     </div>
//                 </td>
//             </tr>    
//         `);
//     })
// }


const checkUserCount = async (docid) => {
    const docRef = await firebase.firestore().collection("Coupons").doc(docid).collection("Users");
    const querySnapshot = await docRef.get();
    return querySnapshot.size;
}


function renderTable(Data, status) {
    RenderTableBody.innerHTML = '';
    Data[status].forEach(async (data) => {
        console.log(data.type, data.subType);
        const userCount = await checkUserCount(data.docid);
        const isReferral = data.type === 'shop' && data.subType === 'referral';
        const isChecked = data.flag === true ? 'checked' : '';
        const flagLabel = data.flag === true ? 'E' : 'D';
        const flagCellClass = isReferral ? '' : 'd-none';
        // console.log(isReferral)
        const rowHtml = `
            <tr id="${data.docid}-remove" style="cursor:pointer;">
                <th>
                    ${data.serNo}
                </th>
                <td  onclick="clickToOpenUsersForm('${data.docid}')">${data.code}</td>
                <td>${data.type}</td>
                <td>${data.subType}</td> 
                <td>${userCount}</td> 
                <td>
                    <div class="mx-3 ${flagCellClass}">
                        <div class="form-check form-switch">
                            <input class="form-check-input" type="checkbox" ${isChecked} role="switch" id="ref-toggle-${data.docid}">
                            <label class="form-check-label" for="ref-toggle-${data.docid}">${flagLabel}</label>
                        </div>
                    </div>
                </td> 
                <td>
                    <button type="button" class="btn btn-sm shadow-none rounded-0 btn-danger" id="${data.docid}" onclick="DeleteAgent('${data.docid}')">
                        <i class="fas fa-trash-alt"></i>
                    </button>
                </td>
            </tr>    
        `;

        $("#RenderTableBody").append(rowHtml);
        // Add event listener for the switch toggle
        if (isReferral) {
            const toggleElement = document.getElementById(`ref-toggle-${data.docid}`);
            toggleElement.addEventListener('change', (event) => {
                const isChecked = event.target.checked;
                document.querySelector(`#${data.docid}-remove .form-check-label`).textContent = isChecked ? 'E' : 'D';
                // Update the flag in Firestore or handle it as required
                updateFlagInFirestore(data.docid, isChecked);
            });
        }
    });
}


function DeleteAgent(docid) {
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this data",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection("Coupons").doc(docid).delete().then(function () {
            document.getElementById(`${docid}-remove`).remove();
            swal("Successfull", "Document Deleted ", "success")
        }).catch(function (e) {
            console.error("Error removing document: ", e)
        })
    });
}

function updateFlagInFirestore(docid, flag) {
    // Update the flag field in the Firestore document
    firebase.firestore().collection('Coupons').doc(docid).update({
        flag: flag
    }).then(() => {
        console.log(`Document ${docid} successfully updated with flag: ${flag}`);
    }).catch((error) => {
        console.error(`Error updating document ${docid}:`, error);
    });
}


renderCoupons();

function clickToOpenUsersForm(docid) {
    localStorage.setItem("CouponDocumentId", docid);
    window.location.href = `./coupon-userforms.html`;
}

function nextPage() {
    tempcollection = [];

    console.log(pagestatus)

    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;

        QUERY.startAfter(lastVisible).limit(10)
            .get().then((querySnapshot) => {
                querySnap = querySnapshot.size
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available")
                }
                else {
                    RenderTableBody.innerHTML = '';
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    querySnapshot.forEach((doc) => {
                        tempcollection.push({
                            docid: doc.id,
                            serNo: ++SerialNumber,
                            ...doc.data()
                        });
                    });

                    originalcollection[pagestatus] = tempcollection;
                    renderTable(originalcollection, pagestatus);
                }
            })
        console.log(pagestatus)

    }
    else {
        if (originalcollection.length - 1 !== pagestatus) {
            RenderTableBody.innerHTML = '';
            renderTable(originalcollection, pagestatus + 1);
            pagestatus++;
            NextBt.disabled = false;
        }
        else {
            NextBt.disabled = true;
            swal("There is no data is available")
        }
        console.log(pagestatus)


    }
    PrevBt.disabled = false;
}


function previousPage() {

    NextBt.disabled = false;
    if (pagestatus > 0) {
        RenderTableBody.innerHTML = '';
        pagestatus--;
        renderTable(originalcollection, pagestatus);
        if (originalcollection.length === 1 && pagestatus === 0) {
            NextBt.disabled = true;
        } else {
            NextBt.disabled = false;
        }
    }

    if (pagestatus === 0) {
        PrevBt.disabled = true;
    }

};

